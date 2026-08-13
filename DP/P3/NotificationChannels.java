interface Notification {
    void send(String message);
}

class EmailNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("[EMAIL NOTIFICATION] " + message);
    }
}

class SMSNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("[SMS NOTIFICATION] " + message);
    }
}

class MobileAppNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("[MOBILE APP NOTIFICATION] " + message);
    }
}
