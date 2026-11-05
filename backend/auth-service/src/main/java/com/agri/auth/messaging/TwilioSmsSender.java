package com.agri.auth.messaging;

import com.agri.auth.exception.OtpDeliveryException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;

@Component
@ConditionalOnProperty(name = "otp.sms.provider", havingValue = "twilio", matchIfMissing = true)
public class TwilioSmsSender implements SmsSender {

    private static final String TWILIO_MESSAGES_URL =
            "https://api.twilio.com/2010-04-01/Accounts/%s/Messages.json";

    private final RestClient restClient;
    private final String accountSid;
    private final String authToken;
    private final String fromNumber;

    public TwilioSmsSender(
            @Value("${otp.sms.twilio.account-sid:}") String accountSid,
            @Value("${otp.sms.twilio.auth-token:}") String authToken,
            @Value("${otp.sms.twilio.from-number:}") String fromNumber) {
        this.restClient = RestClient.create();
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.fromNumber = fromNumber;
    }

    @Override
    public void send(String phone, String message) {
        if (accountSid.isBlank() || authToken.isBlank() || fromNumber.isBlank()) {
            throw new OtpDeliveryException(
                    "SMS delivery is not configured. Set the Twilio account SID, auth token, and sender number"
            );
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("To", phone);
        form.add("From", fromNumber);
        form.add("Body", message);

        try {
            restClient.post()
                    .uri(TWILIO_MESSAGES_URL.formatted(accountSid))
                    .headers(headers -> headers.setBasicAuth(
                            accountSid,
                            authToken,
                            StandardCharsets.UTF_8
                    ))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new OtpDeliveryException(
                    "The SMS provider could not deliver the verification code",
                    exception
            );
        }
    }
}
