package com.example.scmcore.controller;

import com.example.scmcore.dto.ApiResponse;
import com.example.scmcore.model.Company;
import com.example.scmcore.model.Customer;
import com.example.scmcore.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "공급업체 관리", description = "Supplier API")
@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @Operation(summary = "공급업체 목록 조회", description = "COMPANY_TYPE='SUPPLIER' 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<List<Company>>> getSuppliers() {
        List<Company> suppliers = companyService.getSuppliers();
        return ResponseEntity.ok(ApiResponse.success(suppliers));
    }

    @Operation(summary = "공급업체 상세 조회")
    @GetMapping("/{companyId}")
    public ResponseEntity<ApiResponse<Company>> getSupplier(@PathVariable Long companyId) {
        Company company = companyService.getCompanyById(companyId);
        return ResponseEntity.ok(ApiResponse.success(company));
    }

    @Operation(summary = "공급업체 담당자 목록 조회", description = "특정 공급업체의 담당자(CUSTOMER) 조회")
    @GetMapping("/{companyId}/contacts")
    public ResponseEntity<ApiResponse<List<Customer>>> getSupplierContacts(@PathVariable Long companyId) {
        List<Customer> customers = companyService.getCustomersByCompanyId(companyId);
        return ResponseEntity.ok(ApiResponse.success(customers));
    }
}