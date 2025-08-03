package com.anubhav.demo.services;

import com.anubhav.demo.dtos.EmployeeDTO;

import java.util.List;
import java.util.Map;

public interface EmployeeService
{
    EmployeeDTO getEmployeeById(Long id);
    List<EmployeeDTO> getAllEmployees();
    EmployeeDTO createNewEmployee(EmployeeDTO inputEmployee);
    EmployeeDTO updateEmployeeById(Long employeeId, EmployeeDTO employeeDTO);
    boolean deleteEmployeeById(Long employeeId);
    EmployeeDTO updatePartialEmployeeById(Long employeeId, Map<String, Object> updates);
}
