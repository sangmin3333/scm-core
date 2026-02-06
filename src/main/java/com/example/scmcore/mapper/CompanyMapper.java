package com.example.scmcore.mapper;

import com.example.scmcore.model.Company;
import com.example.scmcore.model.Customer;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CompanyMapper {
    List<Company> selectSuppliers();
    Company selectCompanyById(Long companyId);
    List<Customer> selectCustomersByCompanyId(Long companyId);
}