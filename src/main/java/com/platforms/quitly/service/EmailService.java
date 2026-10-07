package com.platforms.quitly.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    private final RestClient restClient;

    private final AuthService authService;

    private final String api;
    public EmailService(@Value("${resend-api}") String apiKey,RestClient restClient,AuthService authService){
        this.api=apiKey;
        this.restClient=restClient;
        this.authService=authService;
    }

    public void sendResetPasswordEmail(String email){
        String resetToken=authService.resetPasswordToken(email);
        String resetLink="http://localhost:8080/auth/v1/reset-password?token="+resetToken;
        Map<String, Object> body = Map.of(
                "from", "Quitly <noreply@quitly.site>",
                "to", List.of(email),
                "subject", "Reset your Quitly password",
                "html", """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Reset your Quitly password</title>
                </head>

                <body style="margin:0; padding:0; background-color:#f5f5f5; font-family:Arial, sans-serif;">

                <div style="max-width:600px; margin:40px auto; background:#ffffff; padding:40px; border-radius:10px;">

                    <h2 style="margin-top:0; color:#222222;">
                        Reset your password
                    </h2>

                    <p style="color:#555555; font-size:16px; line-height:1.6;">
                        We received a request to reset your Quitly password.
                    </p>

                    <p style="color:#555555; font-size:16px; line-height:1.6;">
                        Click the button below to choose a new password.
                    </p>

                    <div style="text-align:center; margin:30px 0;">
                        <a href="%s"
                           style="display:inline-block;
                                  background:#FD6815;
                                  color:#ffffff;
                                  text-decoration:none;
                                  padding:14px 28px;
                                  border-radius:6px;
                                  font-size:16px;
                                  font-weight:bold;">
                            Reset Password
                        </a>
                    </div>

                    <p style="color:#777777; font-size:14px; line-height:1.5;">
                        This link will expire after 15 minutes.
                    </p>

                    <p style="color:#777777; font-size:14px; line-height:1.5;">
                        If you didn't request a password reset, you can safely ignore this email.
                    </p>

                    <hr style="border:none; border-top:1px solid #eeeeee; margin:30px 0;">

                    <p style="color:#999999; font-size:12px;">
                        © 2026 Quitly. All rights reserved.
                    </p>

                </div>

                </body>
                </html>
                """.formatted(resetLink)
        );
        String response=restClient.post()
                .uri("https://api.resend.com/emails")
                .header("Authorization","Bearer "+api)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
        System.out.println(response);
    }


    public void sendVerificationMail(String receiver){
        String token= authService.createVerificationToken(receiver);
        String verificationLink =
                "http://localhost:8080/auth/v1/email/verify?token=" + token;

        Map<String, Object> body = Map.of(
                "from", "Quitly <noreply@quitly.site>",
                "to", List.of(receiver),
                "subject", "Verify your Quitly account",
                "html", """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>

                <body style="
                    margin: 0;
                    padding: 0;
                    background-color: #f5f7fa;
                    font-family: Arial, Helvetica, sans-serif;
                    color: #1f2937;
                ">

                    <div style="
                        max-width: 600px;
                        margin: 40px auto;
                        background: #ffffff;
                        border-radius: 12px;
                        overflow: hidden;
                        box-shadow: 0 4px 20px rgba(0,0,0,0.08);
                    ">

                        <!-- Header -->
                        <div style="
                            padding: 28px 35px;
                            background-color: #111827;
                            text-align: center;
                        ">
                            <h1 style="
                                margin: 0;
                                color: #ffffff;
                                font-size: 28px;
                                letter-spacing: -0.5px;
                            ">
                                Quitly
                            </h1>
                            <p style="
                                margin: 8px 0 0;
                                color: #d1d5db;
                                font-size: 14px;
                            ">
                                Simple links. Smarter sharing.
                            </p>
                        </div>

                        <!-- Content -->
                        <div style="padding: 40px 35px;">

                            <h2 style="
                                margin-top: 0;
                                color: #111827;
                                font-size: 24px;
                            ">
                                Verify your email address
                            </h2>

                            <p style="
                                font-size: 16px;
                                line-height: 1.6;
                                color: #4b5563;
                            ">
                                Welcome to Quitly!
                            </p>

                            <p style="
                                font-size: 16px;
                                line-height: 1.6;
                                color: #4b5563;
                            ">
                                You're almost ready to start using Quitly.
                                Please verify your email address by clicking
                                the button below.
                            </p>

                            <!-- Verification Button -->
                            <div style="
                                text-align: center;
                                margin: 35px 0;
                            ">
                                <a href="%s" style="
                                    display: inline-block;
                                    padding: 14px 28px;
                                    background-color: #FD6815;
                                    color: #ffffff;
                                    text-decoration: none;
                                    border-radius: 8px;
                                    font-size: 16px;
                                    font-weight: bold;
                                ">
                                    Verify My Email
                                </a>
                            </div>

                            <p style="
                                font-size: 14px;
                                line-height: 1.6;
                                color: #6b7280;
                            ">
                                This verification link will expire after
                                15 minutes for security reasons.
                            </p>

                            <p style="
                                font-size: 14px;
                                line-height: 1.6;
                                color: #6b7280;
                            ">
                                If you didn't create a Quitly account, you can
                                safely ignore this email.
                            </p>

                        </div>

                        <!-- Footer -->
                        <div style="
                            padding: 22px 35px;
                            background-color: #f9fafb;
                            border-top: 1px solid #e5e7eb;
                            text-align: center;
                        ">
                            <p style="
                                margin: 0;
                                font-size: 13px;
                                color: #9ca3af;
                            ">
                                © 2026 Quitly. All rights reserved.
                            </p>

                            <p style="
                                margin: 8px 0 0;
                                font-size: 12px;
                                color: #9ca3af;
                            ">
                                This is an automated message. Please do not
                                reply to this email.
                            </p>
                        </div>

                    </div>

                </body>
                </html>
                """.formatted(verificationLink)
        );
        String response=restClient.post()
                .uri("https://api.resend.com/emails")
                .header("Authorization","Bearer "+api)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
    }
}