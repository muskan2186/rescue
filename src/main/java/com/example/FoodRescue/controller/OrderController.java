package com.example.FoodRescue.controller;

import com.example.FoodRescue.dto.OrderDTO;
import com.example.FoodRescue.model.Order;
import com.example.FoodRescue.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public String listUserOrders(Model model,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Order> orders = orderService.getUserOrders(userDetails.getUsername(), PageRequest.of(page, size));
        model.addAttribute("orders", orders);
        return "orders/list";
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public String viewOrder(@PathVariable Long id, Model model) {
        Order order = orderService.getOrder(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid order ID"));
        model.addAttribute("order", order);
        return "orders/view";
    }

    @PostMapping("/place")
    @PreAuthorize("hasRole('ROLE_USER')")
    public String placeOrder(@Valid @ModelAttribute("orderDTO") OrderDTO orderDTO,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "food/view";
        }

        try {
            Order order = orderService.createOrder(orderDTO, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("success",
                    "Order placed successfully. Order ID: " + order.getId());
            return "redirect:/orders/" + order.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Failed to place order: " + e.getMessage());
            return "redirect:/food/" + orderDTO.getFoodItemId();
        }
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    public String updateOrderStatus(@PathVariable Long id,
            @RequestParam Order.OrderStatus status,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, status, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("success", "Order status updated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update order status: " + e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    // REST API endpoints
    @GetMapping("/api/user")
    @PreAuthorize("isAuthenticated()")
    @ResponseBody
    public ResponseEntity<?> getUserOrdersApi(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Order> orders = orderService.getUserOrders(userDetails.getUsername(), PageRequest.of(page, size));
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/api/place")
    @PreAuthorize("hasRole('ROLE_USER')")
    @ResponseBody
    public ResponseEntity<?> placeOrderApi(@Valid @RequestBody OrderDTO orderDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Order order = orderService.createOrder(orderDTO, userDetails.getUsername());
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}