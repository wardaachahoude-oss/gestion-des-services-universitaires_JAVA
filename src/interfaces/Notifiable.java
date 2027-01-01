package interfaces;

import model.Notification;

public interface Notifiable {
    void recevoirNotification(Notification notification);
    void consulterNotifications();
}
