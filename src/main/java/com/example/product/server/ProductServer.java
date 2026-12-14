package com.example.product.server;
import com.example.product.repository.ProductRepository;
import io.grpc.Server;
import io.grpc.ServerBuilder;

/** TODO: Create and start the gRPC server on port 9090. */
public class ProductServer {

    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {

        // TODO: Keep the server running and add a shutdown hook.
        ProductRepository repository = new ProductRepository();
        ProductServiceImpl service = new ProductServiceImpl(repository);

        Server server = ServerBuilder.forPort(PORT)
                .addService(service)
                .build()
                .start();

        System.out.println("Server started on port " + PORT);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down server...");
            server.shutdown();
        }));
        server.awaitTermination();
    }

}
