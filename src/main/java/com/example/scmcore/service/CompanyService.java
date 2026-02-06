package com.example.scmcore.service;

import com.example.scmcore.mapper.CompanyMapper;
import com.example.scmcore.model.Company;
import com.example.scmcore.model.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyMapper companyMapper;

    public List<Company> getSuppliers() {
        log.debug("Fetching all suppliers");
        return companyMapper.selectSuppliers();
    }

    public Company getCompanyById(Long companyId) {
        log.debug("Fetching company: companyId={}", companyId);
        return companyMapper.selectCompanyById(companyId);
    }

    public List<Customer> getCustomersByCompanyId(Long companyId) {
        log.debug("Fetching customers for company: companyId={}", companyId);
        return companyMapper.selectCustomersByCompanyId(companyId);
    }
}