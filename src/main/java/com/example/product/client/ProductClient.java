package com.example.product.client;

import com.example.product.Product;
import com.example.product.ProductRequest;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductServiceGrpc;
import com.google.protobuf.InvalidProtocolBufferException;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    private static void demonstrateSerialization() throws InvalidProtocolBufferException {
        ProductRequest request = ProductRequest.newBuilder().setProductId(150).build();
        byte[] data = request.toByteArray();
        System.out.println("=== Serialization ===");
        System.out.println("Hex: " + HexFormat.ofDelimiter(" ").withUpperCase().formatHex(data));

        ProductRequest decoded = ProductRequest.parseFrom(data);
        System.out.println("Decoded ID: " + decoded.getProductId());
        if (!request.equals(decoded)) {
            throw new IllegalStateException("ProductRequest changed during serialization");
        }
    }

    public static void main(String[] args) throws Exception {
        demonstrateSerialization();

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(HOST, PORT)
                .usePlaintext()
                .build();

        try {
            ProductServiceGrpc.ProductServiceBlockingStub stub =
                    ProductServiceGrpc.newBlockingStub(channel);

            System.out.println("=== GetProduct ===");

            for (int id = 1; id <= 3; id++) {

                ProductRequest request = ProductRequest.newBuilder()
                        .setProductId(id)
                        .build();

                Product product = stub.getProduct(request);

                System.out.println(product);
            }

            System.out.println("=== Available Products ===");

            ProductListRequest listRequest =
                    ProductListRequest.getDefaultInstance();

            ProductListResponse response =
                    stub.getAvailableProducts(listRequest);

            for (Product product : response.getProductsList()) {
                System.out.println(product);
            }

            System.out.println("=== Error Handling ===");

            try {
                ProductRequest request = ProductRequest.newBuilder()
                        .setProductId(999)
                        .build();

                stub.getProduct(request);

            } catch (StatusRuntimeException e) {

                if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                    System.out.println("NOT_FOUND: Product not found");
                } else {
                    throw e;
                }
            }

            System.out.println("=== Deadline Test ===");
            ProductRequest deadlineRequest = ProductRequest.newBuilder()
                    .setProductId(7)
                    .build();
            try {
                Product product = stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(deadlineRequest);
                System.out.println(product);
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() != Status.Code.DEADLINE_EXCEEDED) {
                    throw e;
                }
                System.out.println("DEADLINE_EXCEEDED: Request timed out");
            }

            System.out.println("=== Streaming Products ===");

            Iterator<Product> products =
                    stub.streamProducts(listRequest);

            while (products.hasNext()) {
                Product product = products.next();
                System.out.println(product);
            }

        } finally {
            if (!channel.shutdown().awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        }

    }

}
