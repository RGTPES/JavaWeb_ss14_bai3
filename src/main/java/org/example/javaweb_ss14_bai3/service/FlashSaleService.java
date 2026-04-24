package org.example.javaweb_ss14_bai3.service;

import org.example.javaweb_ss14_bai3.model.Order;
import org.example.javaweb_ss14_bai3.model.Product;
import org.example.javaweb_ss14_bai3.utils.HibernateUtils;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.LockAcquisitionException;
import org.springframework.stereotype.Service;

@Service
public class FlashSaleService {

    public String buyNow(Long productId, Long customerId, Integer quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Product product = session.find(
                    Product.class,
                    productId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (product == null) {
                throw new RuntimeException("San pham khong ton tai");
            }

            if (quantity == null || quantity <= 0) {
                throw new RuntimeException("So luong khong hop le");
            }

            if (product.getStock() == null || product.getStock() < quantity) {
                throw new RuntimeException("Het hang");
            }

            product.setStock(product.getStock() - quantity);
            session.merge(product);

            Order order = new Order();
            order.setCustomerId(customerId);
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setTotalAmount(product.getPrice() * quantity);
            order.setStatus("CONFIRMED");

            session.persist(order);

            tx.commit();
            return "Dat hang thanh cong";

        } catch (LockAcquisitionException | jakarta.persistence.PessimisticLockException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            return "He thong dang ban, vui long thu lai sau";

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();

            if ("Het hang".equals(e.getMessage())) {
                return "Het hang";
            }

            return "Co loi xay ra: " + e.getMessage();
        } finally {
            session.close();
        }
    }
}