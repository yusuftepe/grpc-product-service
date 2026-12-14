# COMP301 Software Architectures – gRPC Product Service

**Yusuf Tepe** · Student number **20232905019**

A Java client queries a gRPC server at `localhost:9090`. The server holds seven products in memory across Electronics, Books, Home and Accessories. Five products are available. All required lab features are implemented.

## Build and run

Use JDK 21 and Maven 3.9.x or a compatible Maven 3.x release. Check that `mvn -version` reports Java 21. On macOS, if Maven selects another installed JDK, run `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` in each terminal.

Open two terminals in the project root. In **terminal 1**, generate the Java classes from [product.proto](src/main/proto/product.proto), compile the project and start the server.

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"
```

Wait for `Server started on port 9090`. Leave the server running and run the client in **terminal 2**.

```bash
mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"
```

The client prints the results and closes its channel. Stop the server with Ctrl+C. Maven generates sources under `target/generated-sources/`. Run the clean build again after editing the schema.

## Expected results

| Client call | Expected result |
| --- | --- |
| GetProduct for IDs 1, 2 and 3 | MacBook Air, Clean Code and iPhone, including the unavailable book |
| GetAvailableProducts | One response containing IDs 1, 3, 4, 6 and 7 |
| GetProduct for ID 999 | NOT_FOUND |
| GetProduct for ID 7 with a two-second deadline | Desk Lamp under normal conditions |
| StreamProducts | Five individual messages, printed as each arrives |

## Reproduce a deadline expiration

Stop the normal server with Ctrl+C. In terminal 1, restart it with a three-second delay for ID 7 only.

```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer" -DsimulateDelay=true
```

Run the same client command in terminal 2. After two seconds the client prints `DEADLINE_EXCEEDED: Request timed out` and continues with streaming. Restart the server without the flag for normal operation.

## Protobuf serialization and schema evolution

Before contacting the server, the client serializes a ProductRequest for ID 150 with `toByteArray()`, decodes it with `parseFrom()` and compares the decoded request with the original.

```text
=== Serialization ===
Hex: 08 96 01
Decoded ID: 150
```

The Product message adds `float rating = 7;` while preserving field numbers 1–6. Each sample product has a rating. The client displays it in lookups, list responses and streamed messages.
