package com.jerzymaj.flightbooking.notification;

import jakarta.mail.MessagingException;

public interface NotificationSender {

    void sendNotification(String recipientEmail, String subject, String text) throws MessagingException;
}
