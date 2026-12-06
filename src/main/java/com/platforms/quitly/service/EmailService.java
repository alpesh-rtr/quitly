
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

    public EmailService(
            @Value("${resend-api}") String apiKey,
            RestClient restClient,
            AuthService authService
    ) {
        this.api = apiKey;
        this.restClient = restClient;
        this.authService = authService;
    }

    // ==============================
    // PASSWORD RESET EMAIL
    // ==============================

    public void sendResetPasswordEmail(String email) {

        String resetToken = authService.resetPasswordToken(email);

        String resetLink =
                "http://localhost:8080/auth/v1/reset-password?token="
                        + resetToken;

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <title>Reset your Quitly password</title>
                </head>
                <body style="margin:0; padding:0; background-color:#FAFAF9; font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; color:#0C0A09; -webkit-font-smoothing:antialiased;">
                  <table role="presentation" cellpadding="0" cellspacing="0" border="0" align="center" style="width:600px; max-width:600px; margin:40px auto; background-color:#FAFAF9;">
                    <tr>
                      <td style="padding:0 16px;">
                        <table role="presentation" cellpadding="0" cellspacing="0" border="0" style="width:568px; max-width:568px; background-color:#FFFFFF; border:1px solid #E7E5E4; border-radius:12px; overflow:hidden;">

                          <!-- Header -->
                          <tr>
                            <td style="padding:24px 32px; border-bottom:1px solid #E7E5E4; background-color:#FFFFFF;">
                              <span style="font-size:20px; font-weight:600; letter-spacing:-0.02em; color:#0C0A09;">
                                quitly
                              </span>
                            </td>
                          </tr>

                          <!-- Content -->
                          <tr>
                            <td style="padding:32px;">
                              <h1 style="margin:0 0 12px 0; font-size:22px; font-weight:600; line-height:1.2; letter-spacing:-0.02em; color:#0C0A09;">
                                Reset your password
                              </h1>

                              <p style="margin:0 0 16px 0; font-size:15px; line-height:1.5; color:#57534E;">
                                We received a request to reset the password for your Quitly account. Click the button below to choose a new password.
                              </p>

                              <!-- Primary CTA -->
                              <table role="presentation" cellpadding="0" cellspacing="0" border="0" style="margin:28px 0;">
                                <tr>
                                  <td style="border-radius:8px; background-color:#4F46E5;">
                                    <a href="%s"
                                       style="display:inline-block; padding:12px 24px; font-size:14px; font-weight:500; color:#FFFFFF; text-decoration:none; border-radius:8px;">
                                      Reset password
                                    </a>
                                  </td>
                                </tr>
                              </table>

                              <p style="margin:0 0 8px 0; font-size:13px; line-height:1.5; color:#57534E;">
                                This link expires in 15 minutes.
                              </p>

                              <p style="margin:0; font-size:13px; line-height:1.5; color:#A8A29E;">
                                If you didn't request a password reset, you can safely ignore this email. Your password will remain unchanged.
                              </p>
                            </td>
                          </tr>

                          <!-- Footer -->
                          <tr>
                            <td style="padding:20px 32px; background-color:#FAFAF9; border-top:1px solid #E7E5E4;">
                              <p style="margin:0; font-size:12px; line-height:1.5; color:#A8A29E;">
                                &copy; 2026 Quitly. Short links without the noise.
                              </p>
                            </td>
                          </tr>

                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(resetLink);

        Map<String, Object> body = Map.of(
                "from", "Quitly <noreply@quitly.site>",
                "to", List.of(email),
                "subject", "Reset your Quitly password",
                "html", html
        );

        sendEmail(body);
    }


    // ==============================
    // EMAIL VERIFICATION
    // ==============================

    public void sendVerificationMail(String receiver) {

        String token = authService.createVerificationToken(receiver);

        String verificationLink =
                "http://localhost:8080/auth/v1/email/verify?token="
                        + token;

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <title>Verify your Quitly account</title>
                </head>

                <body style="margin:0; padding:0; background-color:#FAFAF9; font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; color:#0C0A09; -webkit-font-smoothing:antialiased;">

                  <table role="presentation" cellpadding="0" cellspacing="0" border="0" align="center" style="width:600px; max-width:600px; margin:40px auto; background-color:#FAFAF9;">
                    <tr>
                      <td style="padding:0 16px;">

                        <table role="presentation" cellpadding="0" cellspacing="0" border="0" style="width:568px; max-width:568px; background-color:#FFFFFF; border:1px solid #E7E5E4; border-radius:12px; overflow:hidden;">

                          <!-- Header -->
                          <tr>
                            <td style="padding:24px 32px; border-bottom:1px solid #E7E5E4; background-color:#FFFFFF;">
                              <span style="font-size:20px; font-weight:600; letter-spacing:-0.02em; color:#0C0A09;">
                                quitly
                              </span>

                              <span style="margin-left:8px; font-size:12px; color:#A8A29E;">
                                Short links without the noise
                              </span>
                            </td>
                          </tr>

                          <!-- Content -->
                          <tr>
                            <td style="padding:32px;">

                              <h1 style="margin:0 0 12px 0; font-size:22px; font-weight:600; line-height:1.2; letter-spacing:-0.02em; color:#0C0A09;">
                                Verify your email address
                              </h1>

                              <p style="margin:0 0 16px 0; font-size:15px; line-height:1.5; color:#57534E;">
                                Confirm your email address to activate your Quitly account and start creating custom short links.
                              </p>

                              <!-- Primary CTA -->
                              <table role="presentation" cellpadding="0" cellspacing="0" border="0" style="margin:28px 0;">
                                <tr>
                                  <td style="border-radius:8px; background-color:#4F46E5;">
                                    <a href="%s"
                                       style="display:inline-block; padding:12px 24px; font-size:14px; font-weight:500; color:#FFFFFF; text-decoration:none; border-radius:8px;">
                                      Verify email
                                    </a>
                                  </td>
                                </tr>
                              </table>

                              <p style="margin:0 0 8px 0; font-size:13px; line-height:1.5; color:#57534E;">
                                This verification link expires in 15 minutes.
                              </p>

                              <p style="margin:0; font-size:13px; line-height:1.5; color:#A8A29E;">
                                If you didn't create a Quitly account, you can safely ignore this email.
                              </p>

                            </td>
                          </tr>

                          <!-- Footer -->
                          <tr>
                            <td style="padding:20px 32px; background-color:#FAFAF9; border-top:1px solid #E7E5E4;">
                              <p style="margin:0; font-size:12px; line-height:1.5; color:#A8A29E;">
                                &copy; 2026 Quitly. This is an automated message, please do not reply.
                              </p>
                            </td>
                          </tr>

                        </table>

                      </td>
                    </tr>
                  </table>

                </body>
                </html>
                """.formatted(verificationLink);

        Map<String, Object> body = Map.of(
                "from", "Quitly <noreply@quitly.site>",
                "to", List.of(receiver),
                "subject", "Verify your Quitly account",
                "html", html
        );

        sendEmail(body);
    }


    // ==============================
    // COMMON RESEND EMAIL METHOD
    // ==============================

    private void sendEmail(Map<String, Object> body) {

        restClient.post()
                .uri("https://api.resend.com/emails")
                .header("Authorization", "Bearer " + api)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }
}
