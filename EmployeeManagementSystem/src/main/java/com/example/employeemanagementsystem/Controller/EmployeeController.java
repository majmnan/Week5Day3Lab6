package com.example.employeemanagementsystem.Controller;

import Api.ApiResponse;
import com.example.employeemanagementsystem.Model.Employee;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    ArrayList<Employee> employees = new ArrayList<>();

    //CRUD
    @GetMapping("/get")
    public ResponseEntity<?> getEmployees(){
        if(employees.isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("There is no employee"));
        }else{
            return ResponseEntity.status(HttpStatus.OK).body(employees);
        }
    }

    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(@RequestBody @Valid Employee employee, Errors errors){
        if(errors.hasErrors()){
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(message));
        }
        employees.add(employee);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Employee added successfully"));
    }

    @PutMapping("/update/{index}")
    public ResponseEntity<?> updateEmployee(@PathVariable int index, @RequestBody @Valid Employee employee, Errors errors){
        if(errors.hasErrors()){
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(message));
        }else if(index >= employees.size()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("No employee in this index"));
        }
        employees.set(index, employee);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Employee updated successfully"));
    }

    @DeleteMapping("/delete/{index}")
    public ResponseEntity<?> deleteEmployee(@PathVariable int index){
        if(index >= employees.size()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("No employee in this index"));
        }
        employees.remove(index);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Employee deleted successfully"));
    }


    //Extra Endpoints
    @GetMapping("get-position/{position}")
    public ResponseEntity<?> getEmployeesByPosition(@PathVariable String position){
        if(!position.matches("^(?i)(supervisor|coordinator)$")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Position should be supervisor or coordinator"));
        }

        ArrayList<Employee> positionEmployees = new ArrayList<>();
        for(Employee e : employees){
            if(e.getPosition().equalsIgnoreCase(position)){
                positionEmployees.add(e);
            }
        }

        if(positionEmployees.isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("No employees in this position"));
        }

        return ResponseEntity.status(HttpStatus.OK).body(positionEmployees);
    }

    @GetMapping("/get-age/{minAge}-{maxAge}")
    public ResponseEntity<?> getEmployeesByAge(@PathVariable int minAge, @PathVariable int maxAge){
        if(minAge <= 25 || maxAge <= 25){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Minimum age and maximum age should be greater than 25"));
        }

        ArrayList<Employee> resultEmployees = new ArrayList<>();

        for(Employee e : employees){
            if(minAge < e.getAge() && e.getAge() < maxAge){
                resultEmployees.add(e);
            }
        }

        if(resultEmployees.isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("There is no employees in the target age"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(resultEmployees);
    }


    @PutMapping("/apply-leave/{index}")
    public ResponseEntity<?> applyAnnualLeave(@PathVariable int index){
        if(index >= employees.size()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("There is no employee with this index"));
        }

        Employee e = employees.get(index);
        if(e.isOnLeave()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("This employee is already on leave"));
        }

        if(e.getAnnualLeaves() <= 0){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("This employee has no leaves"));
        }
        e.setOnLeave(true);
        e.setAnnualLeaves(e.getAnnualLeaves()-1);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Annual leave applied successfully"));
    }


    @GetMapping("/get-no-leaves")
    public ResponseEntity<?> getEmployeesHaveNoAnnualLeave(){
        ArrayList<Employee> noLeaveEmployees = new ArrayList<>();
        for(Employee e : employees){
            if(e.getAnnualLeaves() == 0){
                noLeaveEmployees.add(e);
            }
        }

        if(noLeaveEmployees.isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("There is no employees with no leaves"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(noLeaveEmployees);
    }


    @PutMapping("/{requesterId}/promote/{employeeId}")
    public ResponseEntity<?> promoteEmployee(@PathVariable String requesterId ,@PathVariable String employeeId){
        Employee employee = null;
        Employee requester = null;

        if(requesterId.equalsIgnoreCase(employeeId)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("An employee can't promote himself"));
        }

        for(Employee e : employees){
            if(e.getId().equalsIgnoreCase(employeeId)){
                employee = e;
            }
            if(e.getId().equalsIgnoreCase(requesterId)){
                requester = e;
            }
        }

        if(employee == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("There is no employee with this id"));
        }
        if(requester == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("There is no employee (Requester) with this id"));
        }
        if(employee.getPosition().equalsIgnoreCase("supervisor")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("The employee is already a supervisor"));
        }
        if(!requester.getPosition().equalsIgnoreCase("supervisor")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Not supervisor users can't do promotion!"));
        }
        if(employee.getAge() < 30){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Users less than 30 years old can't be promoted!"));
        }
        if(employee.isOnLeave()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Can't promote a user on leave"));
        }



        employee.setPosition("Supervisor");
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("The employee promoted to supervisor successfully!"));
    }


}
