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
                throw new RuntimeException("Sản phẩm không tồn tại");
            }

            if (quantity == null || quantity <= 0) {
                throw new RuntimeException("Số lượng không hợp lệ");
            }

            if (product.getStock() == null || product.getStock() < quantity) {
                tx.rollback();
                return "Hết hàng";
            }

            Order order = new Order();
            order.setCustomerId(customerId);
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setTotalAmount(product.getPrice() * quantity);
            order.setStatus("CONFIRMED");

            product.setStock(product.getStock() - quantity);

            session.persist(order);
            session.merge(product);

            tx.commit();
            return "Đặt hàng thành công";

        } catch (LockAcquisitionException e) {
            if (tx != null) tx.rollback();
            return "Hệ thống đang bận, vui lòng thử lại sau";

        } catch (jakarta.persistence.PessimisticLockException e) {
            if (tx != null) tx.rollback();
            return "Hệ thống đang bận, vui lòng thử lại sau";

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return "Có lỗi xảy ra";
        } finally {
            session.close();
        }
    }
}
