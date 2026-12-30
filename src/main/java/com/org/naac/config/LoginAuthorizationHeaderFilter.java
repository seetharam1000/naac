package com.org.naac.config;

import graphql.language.Field;
import graphql.language.OperationDefinition;
import graphql.language.Selection;
import graphql.parser.Parser;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class LoginAuthorizationHeaderFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    jakarta.servlet.FilterChain filterChain)
            throws ServletException, IOException {
        if (!"POST".equalsIgnoreCase(request.getMethod()) || !isGraphqlEndpoint(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        byte[] body = request.getInputStream().readAllBytes();
        HttpServletRequest replayableRequest = new ReplayableRequest(request, body);
        if (isLoginOnlyMutation(body)) {
            replayableRequest = new AuthorizationHeaderOmittingRequest(replayableRequest);
        }
        filterChain.doFilter(replayableRequest, response);
    }

    private boolean isGraphqlEndpoint(HttpServletRequest request) {
        return (request.getContextPath() + "/graphql").equals(request.getRequestURI());
    }

    private boolean isLoginOnlyMutation(byte[] body) {
        try {
            String query = readJsonStringProperty(new String(body, StandardCharsets.UTF_8), "query");
            if (query == null) {
                return false;
            }

            List<OperationDefinition> operations = Parser.parse(query).getDefinitions().stream()
                    .filter(OperationDefinition.class::isInstance)
                    .map(OperationDefinition.class::cast)
                    .toList();

            if (operations.size() != 1) {
                return false;
            }

            OperationDefinition operation = operations.getFirst();
            if (operation.getOperation() != OperationDefinition.Operation.MUTATION
                    || operation.getSelectionSet().getSelections().size() != 1) {
                return false;
            }

            Selection<?> selection = operation.getSelectionSet().getSelections().getFirst();
            return selection instanceof Field field && "login".equals(field.getName());
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private String readJsonStringProperty(String json, String property) {
        int index = skipWhitespace(json, 0);
        if (index >= json.length() || json.charAt(index++) != '{') {
            return null;
        }

        while (index < json.length()) {
            index = skipWhitespace(json, index);
            if (index >= json.length() || json.charAt(index) == '}') {
                return null;
            }

            JsonString key = readJsonString(json, index);
            if (key == null) {
                return null;
            }
            index = skipWhitespace(json, key.nextIndex());
            if (index >= json.length() || json.charAt(index++) != ':') {
                return null;
            }
            index = skipWhitespace(json, index);

            if (property.equals(key.value())) {
                JsonString value = readJsonString(json, index);
                return value == null ? null : value.value();
            }

            index = skipJsonValue(json, index);
            if (index < 0) {
                return null;
            }
            index = skipWhitespace(json, index);
            if (index < json.length() && json.charAt(index) == ',') {
                index++;
            } else if (index < json.length() && json.charAt(index) != '}') {
                return null;
            }
        }
        return null;
    }

    private JsonString readJsonString(String json, int index) {
        if (index >= json.length() || json.charAt(index++) != '"') {
            return null;
        }

        StringBuilder value = new StringBuilder();
        while (index < json.length()) {
            char character = json.charAt(index++);
            if (character == '"') {
                return new JsonString(value.toString(), index);
            }
            if (character != '\\') {
                value.append(character);
                continue;
            }
            if (index >= json.length()) {
                return null;
            }

            char escaped = json.charAt(index++);
            switch (escaped) {
                case '"', '\\', '/' -> value.append(escaped);
                case 'b' -> value.append('\b');
                case 'f' -> value.append('\f');
                case 'n' -> value.append('\n');
                case 'r' -> value.append('\r');
                case 't' -> value.append('\t');
                case 'u' -> {
                    if (index + 4 > json.length()) {
                        return null;
                    }
                    try {
                        value.append((char) Integer.parseInt(json.substring(index, index + 4), 16));
                    } catch (NumberFormatException exception) {
                        return null;
                    }
                    index += 4;
                }
                default -> {
                    return null;
                }
            }
        }
        return null;
    }

    private int skipJsonValue(String json, int index) {
        if (index >= json.length()) {
            return -1;
        }
        char first = json.charAt(index);
        if (first == '"') {
            JsonString string = readJsonString(json, index);
            return string == null ? -1 : string.nextIndex();
        }
        if (first != '{' && first != '[') {
            while (index < json.length() && json.charAt(index) != ','
                    && json.charAt(index) != '}' && json.charAt(index) != ']') {
                index++;
            }
            return index;
        }

        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (; index < json.length(); index++) {
            char character = json.charAt(index);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (character == '\\') {
                    escaped = true;
                } else if (character == '"') {
                    inString = false;
                }
            } else if (character == '"') {
                inString = true;
            } else if (character == '{' || character == '[') {
                depth++;
            } else if (character == '}' || character == ']') {
                depth--;
                if (depth == 0) {
                    return index + 1;
                }
            }
        }
        return -1;
    }

    private int skipWhitespace(String value, int index) {
        while (index < value.length() && Character.isWhitespace(value.charAt(index))) {
            index++;
        }
        return index;
    }

    private record JsonString(String value, int nextIndex) {
    }

    private static class ReplayableRequest extends HttpServletRequestWrapper {
        private final byte[] body;

        private ReplayableRequest(HttpServletRequest request, byte[] body) {
            super(request);
            this.body = body;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream input = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override
                public int read() {
                    return input.read();
                }

                @Override
                public boolean isFinished() {
                    return input.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                    try {
                        if (input.available() > 0) {
                            readListener.onDataAvailable();
                        }
                        if (input.available() == 0) {
                            readListener.onAllDataRead();
                        }
                    } catch (IOException exception) {
                        readListener.onError(exception);
                    }
                }
            };
        }

        @Override
        public BufferedReader getReader() throws IOException {
            String encoding = getCharacterEncoding();
            Charset charset = encoding == null ? StandardCharsets.UTF_8 : Charset.forName(encoding);
            return new BufferedReader(new InputStreamReader(getInputStream(), charset));
        }
    }

    private static class AuthorizationHeaderOmittingRequest extends HttpServletRequestWrapper {
        private AuthorizationHeaderOmittingRequest(HttpServletRequest request) {
            super(request);
        }

        @Override
        public String getHeader(String name) {
            return "Authorization".equalsIgnoreCase(name) ? null : super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            return "Authorization".equalsIgnoreCase(name)
                    ? Collections.emptyEnumeration()
                    : super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> names = new ArrayList<>();
            Enumeration<String> headers = super.getHeaderNames();
            while (headers.hasMoreElements()) {
                String name = headers.nextElement();
                if (!"Authorization".equalsIgnoreCase(name)) {
                    names.add(name);
                }
            }
            return Collections.enumeration(names);
        }
    }
}