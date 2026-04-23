package org.example.javaweb_ss14_bai3.repository;


import org.example.javaweb_ss14_bai3.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
}
