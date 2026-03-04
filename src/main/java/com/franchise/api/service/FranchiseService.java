package com.franchise.api.service;

import com.franchise.api.dto.FranchiseDtos.*;
import com.franchise.api.exception.FranchiseExceptions.*;
import com.franchise.api.model.Branch;
import com.franchise.api.model.Franchise;
import com.franchise.api.model.Product;
import com.franchise.api.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class FranchiseService {

    private final FranchiseRepository franchiseRepository;

    // ─── FRANCHISE ───────────────────────────────────────

    public Mono<Franchise> createFranchise(CreateFranchiseRequest request) {
        Franchise franchise = Franchise.builder()
                .name(request.getName())
                .branches(new ArrayList<>())
                .build();
        return franchiseRepository.save(franchise);
    }

    public Flux<Franchise> getAllFranchises() {
        return franchiseRepository.findAll();
    }

    public Mono<Franchise> getFranchiseById(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(franchiseId)));
    }

    public Mono<Franchise> updateFranchiseName(String franchiseId, UpdateNameRequest request) {
        return getFranchiseById(franchiseId)
                .flatMap(franchise -> {
                    franchise.setName(request.getName());
                    return franchiseRepository.save(franchise);
                });
    }

    // ─── BRANCH ──────────────────────────────────────────

    public Mono<Franchise> addBranch(String franchiseId, CreateBranchRequest request) {
        return getFranchiseById(franchiseId)
                .flatMap(franchise -> {
                    boolean exists = franchise.getBranches().stream()
                            .anyMatch(b -> b.getName().equalsIgnoreCase(request.getName()));
                    if (exists) {
                        return Mono.error(new DuplicateNameException(
                                "Ya existe una sucursal con nombre: " + request.getName()));
                    }
                    Branch branch = Branch.builder()
                            .name(request.getName())
                            .products(new ArrayList<>())
                            .build();
                    franchise.getBranches().add(branch);
                    return franchiseRepository.save(franchise);
                });
    }

    public Mono<Franchise> updateBranchName(String franchiseId, String branchName,
                                             UpdateNameRequest request) {
        return getFranchiseById(franchiseId)
                .flatMap(franchise -> {
                    Branch branch = findBranch(franchise, branchName);
                    branch.setName(request.getName());
                    return franchiseRepository.save(franchise);
                });
    }

    // ─── PRODUCT ─────────────────────────────────────────

    public Mono<Franchise> addProduct(String franchiseId, String branchName,
                                       CreateProductRequest request) {
        return getFranchiseById(franchiseId)
                .flatMap(franchise -> {
                    Branch branch = findBranch(franchise, branchName);
                    boolean exists = branch.getProducts().stream()
                            .anyMatch(p -> p.getName().equalsIgnoreCase(request.getName()));
                    if (exists) {
                        return Mono.error(new DuplicateNameException(
                                "Ya existe un producto con nombre: " + request.getName()
                                        + " en la sucursal: " + branchName));
                    }
                    Product product = Product.builder()
                            .name(request.getName())
                            .stock(request.getStock())
                            .build();
                    branch.getProducts().add(product);
                    return franchiseRepository.save(franchise);
                });
    }

    public Mono<Franchise> removeProduct(String franchiseId, String branchName,
                                          String productName) {
        return getFranchiseById(franchiseId)
                .flatMap(franchise -> {
                    Branch branch = findBranch(franchise, branchName);
                    boolean removed = branch.getProducts()
                            .removeIf(p -> p.getName().equalsIgnoreCase(productName));
                    if (!removed) {
                        return Mono.error(new ProductNotFoundException(productName));
                    }
                    return franchiseRepository.save(franchise);
                });
    }

    public Mono<Franchise> updateProductStock(String franchiseId, String branchName,
                                               String productName, UpdateStockRequest request) {
        return getFranchiseById(franchiseId)
                .flatMap(franchise -> {
                    Branch branch = findBranch(franchise, branchName);
                    Product product = findProduct(branch, productName);
                    product.setStock(request.getStock());
                    return franchiseRepository.save(franchise);
                });
    }

    public Mono<Franchise> updateProductName(String franchiseId, String branchName,
                                              String productName, UpdateNameRequest request) {
        return getFranchiseById(franchiseId)
                .flatMap(franchise -> {
                    Branch branch = findBranch(franchise, branchName);
                    Product product = findProduct(branch, productName);
                    product.setName(request.getName());
                    return franchiseRepository.save(franchise);
                });
    }

    // ─── QUERIES ─────────────────────────────────────────

    public Flux<TopStockProductResponse> getTopStockProductsByBranch(String franchiseId) {
        return getFranchiseById(franchiseId)
                .flatMapMany(franchise ->
                        Flux.fromIterable(franchise.getBranches())
                                .filter(branch -> !branch.getProducts().isEmpty())
                                .map(branch -> {
                                    Product topProduct = branch.getProducts().stream()
                                            .max(Comparator.comparingInt(Product::getStock))
                                            .orElseThrow();
                                    return TopStockProductResponse.builder()
                                            .branchName(branch.getName())
                                            .productName(topProduct.getName())
                                            .stock(topProduct.getStock())
                                            .build();
                                })
                );
    }

    // ─── HELPERS ─────────────────────────────────────────

    private Branch findBranch(Franchise franchise, String branchName) {
        return franchise.getBranches().stream()
                .filter(b -> b.getName().equalsIgnoreCase(branchName))
                .findFirst()
                .orElseThrow(() -> new BranchNotFoundException(branchName));
    }

    private Product findProduct(Branch branch, String productName) {
        return branch.getProducts().stream()
                .filter(p -> p.getName().equalsIgnoreCase(productName))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException(productName));
    }
}
