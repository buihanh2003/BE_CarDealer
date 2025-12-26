package com.example.cardealer.service;

import com.example.cardealer.model.dto.email.EmailDTO;

import java.io.IOException;

public interface EmailService {
    boolean sendEmail(EmailDTO email) throws IOException;
}
