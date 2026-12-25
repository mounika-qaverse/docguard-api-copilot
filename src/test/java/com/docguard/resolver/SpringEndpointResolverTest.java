package com.docguard.resolver;

import com.docguard.model.Endpoint;
import com.docguard.model.Parameter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpringEndpointResolverTest {
    @TempDir
    Path tempDir;

    @Test
    void resolvesClassLevelAndMethodLevelMappings() throws IOException {
        Path sourceFile = Files.createTempFile("docguard-endpoints-", ".java");
        Files.writeString(sourceFile, "import org.springframework.web.bind.annotation.*;\n" +
                "@RestController\n" +
                "@RequestMapping(path = \"/api\")\n" +
                "class UserController {\n" +
                "  @GetMapping(path = \"/users\")\n" +
                "  public String listUsers() { return \"x\"; }\n" +
                "}\n");

        SpringEndpointResolver resolver = new SpringEndpointResolver();
        List<Endpoint> endpoints = resolver.resolve(sourceFile);

        assertEquals(1, endpoints.size());
        Endpoint endpoint = endpoints.get(0);
        assertEquals("GET", endpoint.getMethod());
        assertEquals("/api/users", endpoint.getPath());
        assertEquals("UserController", endpoint.getSourceClass());
        assertEquals("listUsers", endpoint.getSourceMethod());
        assertEquals("String", endpoint.getResponseType());
    }

    @Test
    void resolvesClassLevelPrefixWithoutCreatingSyntheticEndpoints() throws IOException {
        Path sourceFile = Files.createTempFile("docguard-prefix-regression-", ".java");
        Files.writeString(sourceFile, "import org.springframework.web.bind.annotation.*;\n" +
                "@RestController\n" +
                "@RequestMapping(\"/api\")\n" +
                "class UserController {\n" +
                "  @GetMapping(\"/users/{userId}\")\n" +
                "  public UserDto getUser(@PathVariable String userId, @RequestParam(required = false) String expand) { return new UserDto(); }\n" +
                "}\n" +
                "class UserDto {}\n");

        SpringEndpointResolver resolver = new SpringEndpointResolver();
        List<Endpoint> endpoints = resolver.resolve(sourceFile);

        assertEquals(1, endpoints.size());
        Endpoint endpoint = endpoints.get(0);
        assertEquals("GET", endpoint.getMethod());
        assertEquals("/api/users/{userId}", endpoint.getPath());
        assertEquals("UserController", endpoint.getSourceClass());
        assertEquals("getUser", endpoint.getSourceMethod());
        assertTrue(endpoints.stream().noneMatch(e -> "/api".equals(e.getMethod())));
    }

    @Test
    void resolvesMultipleMethodsAndPaths() throws IOException {
        Path sourceFile = Files.createTempFile("docguard-multi-", ".java");
        Files.writeString(sourceFile, "import org.springframework.web.bind.annotation.*;\n" +
                "@RestController\n" +
                "class MultiController {\n" +
                "  @RequestMapping(path = {\"/one\", \"/two\"}, method = {RequestMethod.GET, RequestMethod.POST})\n" +
                "  public String route() { return \"x\"; }\n" +
                "}\n");

        SpringEndpointResolver resolver = new SpringEndpointResolver();
        List<Endpoint> endpoints = resolver.resolve(sourceFile);

        assertEquals(4, endpoints.size());
        assertTrue(endpoints.stream().anyMatch(e -> "/one".equals(e.getPath()) && "GET".equals(e.getMethod())));
        assertTrue(endpoints.stream().anyMatch(e -> "/two".equals(e.getPath()) && "POST".equals(e.getMethod())));
    }

    @Test
    void extractsPathVariableQueryParamAndRequestBody() throws IOException {
        Path sourceFile = Files.createTempFile("docguard-params-", ".java");
        Files.writeString(sourceFile, "import org.springframework.web.bind.annotation.*;\n" +
                "@RestController\n" +
                "class ParamController {\n" +
                "  @GetMapping(\"/users/{userId}\")\n" +
                "  public String getUser(@PathVariable String userId, @RequestParam String page, @RequestBody UserDto dto) { return \"x\"; }\n" +
                "}\n" +
                "class UserDto {}\n");

        SpringEndpointResolver resolver = new SpringEndpointResolver();
        List<Endpoint> endpoints = resolver.resolve(sourceFile);

        assertEquals(1, endpoints.size());
        Endpoint endpoint = endpoints.get(0);
        assertEquals(List.of("userId: String"), endpoint.getPathVariables());
        assertEquals(List.of("page: String"), endpoint.getQueryParams());
        assertEquals("UserDto", endpoint.getRequestBody());
    }

    @Test
    void extractsAnnotationAliasesAndParameterTypesForFr6() throws IOException {
        Path sourceFile = tempDir.resolve("AliasController.java");
        Files.writeString(sourceFile, """
                class AliasController {
                  @GetMapping("/users/{id}")
                  String find(@PathVariable("id") long userId,
                              @RequestParam(name = "page-size") Integer size,
                              @RequestParam String filter) { return ""; }
                }
                """);

        Endpoint endpoint = new SpringEndpointResolver().resolve(sourceFile).get(0);

        assertEquals(List.of("id: long"), endpoint.getPathVariables());
        assertEquals(List.of("page-size: Integer", "filter: String"), endpoint.getQueryParams());
    }

    @Test
    void rejectsUnresolvedMappingPathForEh4() throws IOException {
        Path sourceFile = tempDir.resolve("UnresolvedController.java");
        Files.writeString(sourceFile, """
                class UnresolvedController {
                  @GetMapping(path = {"/valid", PATH})
                  String find() { return ""; }
                }
                """);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new SpringEndpointResolver().resolve(sourceFile));

        assertTrue(error.getMessage().contains("unresolved annotation value"));
        assertTrue(error.getMessage().contains(sourceFile.toString()));
    }

    @Test
    void rejectsUnresolvedRequestMethodForEh4() throws IOException {
        Path sourceFile = tempDir.resolve("UnresolvedMethod.java");
        Files.writeString(sourceFile, """
                class UnresolvedMethod {
                  @RequestMapping(path = "/users", method = METHODS)
                  String find() { return ""; }
                }
                """);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new SpringEndpointResolver().resolve(sourceFile));

        assertTrue(error.getMessage().contains("unresolved HTTP method"));
    }

    @Test
    void rejectsUnresolvedParameterAliasForEh4() throws IOException {
        Path sourceFile = tempDir.resolve("UnresolvedAlias.java");
        Files.writeString(sourceFile, """
                class UnresolvedAlias {
                  @GetMapping("/users")
                  String find(@RequestParam(name = PARAMETER_NAME) String filter) { return ""; }
                }
                """);

        assertThrows(IllegalArgumentException.class, () -> new SpringEndpointResolver().resolve(sourceFile));
    }

    @Test
    void rejectsUnsupportedMappingStyle() throws IOException {
        Path sourceFile = Files.createTempFile("docguard-unsupported-", ".java");
        Files.writeString(sourceFile, "import org.springframework.web.bind.annotation.*;\n" +
                "@RestController\n" +
                "class UnsupportedController {\n" +
                "  @CustomMapping(\"/x\")\n" +
                "  public String route() { return \"x\"; }\n" +
                "}\n");

        SpringEndpointResolver resolver = new SpringEndpointResolver();
        List<Endpoint> endpoints = resolver.resolve(sourceFile);

        assertTrue(endpoints.isEmpty());
    }
}
