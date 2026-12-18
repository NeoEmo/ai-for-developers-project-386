# TypeSpec contract with a generated Java SDK

The HTTP API is defined once in TypeSpec (`app/contracts/main.tsp`), compiled to OpenAPI 3.0 (`app/contracts/openapi/openapi.yaml`), and used to generate a Java SDK (`app/sdk/java`) with OpenAPI Generator. The server implements this contract, and an integration test exercises the API through the generated SDK.

**Considered Options:** hand-written OpenAPI or hand-written server DTOs and client — rejected to keep one source of truth for the API.

**Consequences:** changing the contract requires regenerating the OpenAPI specification and SDK.
