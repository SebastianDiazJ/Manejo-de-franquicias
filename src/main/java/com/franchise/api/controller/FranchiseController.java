package com.franchise.api.controller;

import com.franchise.api.dto.FranchiseDtos.*;
import com.franchise.api.model.Franchise;
import com.franchise.api.service.FranchiseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises")
@RequiredArgsConstructor
@Tag(name = "Franquicias", description = "API para gestión de franquicias, sucursales y productos Especialmente Desarrollada para accenture :)")
public class FranchiseController {

    private final FranchiseService franchiseService;

    // ─── FRANCHISE ───────────────────────────────────────

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear nueva franquicia")
    public Mono<Franchise> createFranchise(@Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseService.createFranchise(request);
    }

    @GetMapping
    @Operation(summary = "Listar todas las franquicias")
    public Flux<Franchise> getAllFranchises() {
        return franchiseService.getAllFranchises();
    }

    @GetMapping("/{franchiseId}")
    @Operation(summary = "Obtener franquicia por ID")
    public Mono<Franchise> getFranchise(@PathVariable String franchiseId) {
        return franchiseService.getFranchiseById(franchiseId);
    }

    @PutMapping("/{franchiseId}/name")
    @Operation(summary = "Actualizar nombre de franquicia")
    public Mono<Franchise> updateFranchiseName(
            @PathVariable String franchiseId,
            @Valid @RequestBody UpdateNameRequest request) {
        return franchiseService.updateFranchiseName(franchiseId, request);
    }

    // ─── BRANCH ──────────────────────────────────────────

    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar sucursal a franquicia")
    public Mono<Franchise> addBranch(
            @PathVariable String franchiseId,
            @Valid @RequestBody CreateBranchRequest request) {
        return franchiseService.addBranch(franchiseId, request);
    }

    @PutMapping("/{franchiseId}/branches/{branchName}/name")
    @Operation(summary = "Actualizar nombre de sucursal")
    public Mono<Franchise> updateBranchName(
            @PathVariable String franchiseId,
            @PathVariable String branchName,
            @Valid @RequestBody UpdateNameRequest request) {
        return franchiseService.updateBranchName(franchiseId, branchName, request);
    }

    // ─── PRODUCT ─────────────────────────────────────────

    @PostMapping("/{franchiseId}/branches/{branchName}/products")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar producto a sucursal")
    public Mono<Franchise> addProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchName,
            @Valid @RequestBody CreateProductRequest request) {
        return franchiseService.addProduct(franchiseId, branchName, request);
    }

    @DeleteMapping("/{franchiseId}/branches/{branchName}/products/{productName}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar producto de sucursal")
    public Mono<Void> removeProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchName,
            @PathVariable String productName) {
        return franchiseService.removeProduct(franchiseId, branchName, productName).then();
    }

    @PutMapping("/{franchiseId}/branches/{branchName}/products/{productName}/stock")
    @Operation(summary = "Modificar stock de producto")
    public Mono<Franchise> updateStock(
            @PathVariable String franchiseId,
            @PathVariable String branchName,
            @PathVariable String productName,
            @Valid @RequestBody UpdateStockRequest request) {
        return franchiseService.updateProductStock(franchiseId, branchName, productName, request);
    }

    @PutMapping("/{franchiseId}/branches/{branchName}/products/{productName}/name")
    @Operation(summary = "Actualizar nombre de producto")
    public Mono<Franchise> updateProductName(
            @PathVariable String franchiseId,
            @PathVariable String branchName,
            @PathVariable String productName,
            @Valid @RequestBody UpdateNameRequest request) {
        return franchiseService.updateProductName(franchiseId, branchName, productName, request);
    }

    // ─── QUERIES ─────────────────────────────────────────

    @GetMapping("/{franchiseId}/top-stock-products")
    @Operation(summary = "Producto con más stock por sucursal en una franquicia")
    public Flux<TopStockProductResponse> getTopStockProducts(
            @PathVariable String franchiseId) {
        return franchiseService.getTopStockProductsByBranch(franchiseId);
    }
}
