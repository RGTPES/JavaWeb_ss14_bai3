package org.example.javaweb_ss14_bai3.controller;


import org.example.javaweb_ss14_bai3.service.FlashSaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FlashSaleController {

    @Autowired
    private FlashSaleService flashSaleService;

    @GetMapping("/buy")
    public String buy(@RequestParam Long productId,
                      @RequestParam Long customerId,
                      @RequestParam Integer quantity) {
        return flashSaleService.buyNow(productId, customerId, quantity);
    }
}
