package com.example.glucoma.network.model;

public class SignUpRequest {

    public String name;
    public String mobile;
    public String email;
    public String dob;
    public String password;

    public SignUpRequest(String name, String mobile, String email,
                         String dob, String password) {
        this.name = name;
        this.mobile = mobile;
        this.email = email;
        this.dob = dob;
        this.password = password;
    }
}
