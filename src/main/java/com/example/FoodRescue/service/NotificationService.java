package com.example.FoodRescue.service;

import com.example.FoodRescue.model.AppUser;
import com.example.FoodRescue.model.Notification;
import com.example.FoodRescue.model.Order;
import com.example.FoodRescue.model.FoodItem;
import com.example.FoodRescue.repository.NotificationRepository;
import com.example.FoodRescue.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.time.LocalDateTime;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AppUserRepository userRepository;

    @Autowired
    public NotificationService(NotificationRepository notificationRepository,
            AppUserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public void notifyNewOrder(Order order) {
        // Notify restaurant owner
        AppUser restaurantOwner = order.getFoodItem().getRestaurant().getOwner();
        createNotification(
                restaurantOwner,
                "New Order Received",
                String.format("New order #%d received for %s", order.getId(), order.getFoodItem().getName()),
                Notification.NotificationType.ORDER_UPDATE);
    }

    public void notifyOrderStatusChange(Order order) {
        // Notify customer
        createNotification(
                order.getUser(),
                "Order Status Updated",
                String.format("Your order #%d status has been updated to: %s", order.getId(), order.getStatus()),
                Notification.NotificationType.ORDER_UPDATE);
    }

    public void notifyNewFoodItem(FoodItem foodItem) {
        // Notify users in the same city
        List<AppUser> nearbyUsers = userRepository.findByCity(foodItem.getRestaurant().getCity());
        for (AppUser user : nearbyUsers) {
            createNotification(
                    user,
                    "New Food Available",
                    String.format("New food item '%s' is available at %s",
                            foodItem.getName(), foodItem.getRestaurant().getName()),
                    Notification.NotificationType.NEW_FOOD_ITEM);
        }
    }

    public void notifyFoodExpiringSoon(FoodItem foodItem) {
        AppUser owner = foodItem.getRestaurant().getOwner();
        createNotification(
                owner,
                "Food Item Expiring Soon",
                String.format("Your food item '%s' is expiring soon", foodItem.getName()),
                Notification.NotificationType.FOOD_EXPIRING);
    }

    public Page<Notification> getUserNotifications(String username, Pageable pageable) {
        return notificationRepository.findByUserUsernameOrderByCreatedAtDesc(username, pageable);
    }

    public void markNotificationAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setReadFlag(true);
            notificationRepository.save(notification);
        });
    }

    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    private Notification createNotification(AppUser user, String title, String message,
            Notification.NotificationType type) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setCreatedAt(LocalDateTime.now());
        return notificationRepository.save(notification);
    }
}