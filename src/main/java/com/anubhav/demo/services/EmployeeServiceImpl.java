package com.anubhav.demo.services;

import com.anubhav.demo.dtos.EmployeeDTO;
import com.anubhav.demo.exceptions.ResourceNotFoundException;
import com.anubhav.demo.models.Employee;
import com.anubhav.demo.repositories.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.ReflectionUtils;
import org.springframework.stereotype.Service;
import org.modelmapper.ModelMapper;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService
{
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;

    @Override
    public EmployeeDTO getEmployeeById(Long id)
    {
        Employee employee =  this.employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: "+id));
        EmployeeDTO employeeDTO =  this.modelMapper.map(employee, EmployeeDTO.class);
        return employeeDTO;
    }

    @Override
    public List<EmployeeDTO> getAllEmployees()
    {
        List<Employee> employees = this.employeeRepository.findAll();
        return employees
                .stream()
                .map(employee -> this.modelMapper.map(employee, EmployeeDTO.class))
                .collect(Collectors.toList());

    }

    @Override
    public EmployeeDTO createNewEmployee(EmployeeDTO inputEmployee)
    {
        Employee employee = this.modelMapper.map(inputEmployee, Employee.class);
        employee.setId(null);
        employee = this.employeeRepository.save(employee);
        return this.modelMapper.map(employee, EmployeeDTO.class);
    }

    @Override
    public EmployeeDTO updateEmployeeById(Long employeeId, EmployeeDTO employeeDTO)
    {
        isExistsByEmployeeId(employeeId);
        Employee employee = this.modelMapper.map(employeeDTO, Employee.class);
        employee.setId(employeeId);
        employee = this.employeeRepository.save(employee);
        return this.modelMapper.map(employee, EmployeeDTO.class);
    }

    @Override
    public boolean deleteEmployeeById(Long employeeId)
    {
        isExistsByEmployeeId(employeeId);
        this.employeeRepository.deleteById(employeeId);
        return true;
    }

    @Override
    public EmployeeDTO updatePartialEmployeeById(Long employeeId, Map<String, Object> updates)
    {
        isExistsByEmployeeId(employeeId);
        final Employee employee = employeeRepository.findById(employeeId).get();

        updates.forEach((fieldName, value) ->
        {
            Field field = ReflectionUtils.findField(Employee.class, fieldName);

            if(field != null)
            {
                field.setAccessible(true);
                ReflectionUtils.setField(field, employee, value);
            }
            else
            {
                throw new ResourceNotFoundException("Field '" + fieldName + "' not found in Employee class.");
            }
        });

        Employee saveEmployee = this.employeeRepository.save(employee);
        return this.modelMapper.map(saveEmployee, EmployeeDTO.class);
    }

    private void isExistsByEmployeeId(Long employeeId)
    {
        boolean exists = employeeRepository.existsById(employeeId);
        if(!exists) throw new ResourceNotFoundException("Employee not found with id: "+employeeId);
    }
}
