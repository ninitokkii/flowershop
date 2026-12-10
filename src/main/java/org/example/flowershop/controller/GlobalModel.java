package org.example.flowershop.controller;
import java.util.*;
import org.example.flowershop.entity.*;
import org.example.flowershop.repository.*;
import org.example.flowershop.service.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.*;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ControllerAdvice;
/** Danh mục cho thanh đầu trang ở mọi trang. */
@ControllerAdvice
public class GlobalModel {
    private final ProductService service;
    public GlobalModel(ProductService service) { this.service = service; }

    @ModelAttribute("categories")
    public List<Category> categories() { return service.findCategories(); }
}
