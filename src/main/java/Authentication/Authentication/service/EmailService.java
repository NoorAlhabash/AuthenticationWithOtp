package Authentication.Authentication.service;

import Authentication.Authentication.dto.EmailDetails;

public interface EmailService {
    void sendEmail(EmailDetails emailDetails);
}
