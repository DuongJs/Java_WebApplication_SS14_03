package org.example.ex_03.service;

import jakarta.persistence.OptimisticLockException;
import org.example.ex_03.model.Order;
import org.example.ex_03.model.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.StaleObjectStateException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final SessionFactory sessionFactory;

    public OrderService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Transactional
    public String placeOrder(Long productId, Long userId) {
        try {
            Session session = sessionFactory.getCurrentSession();

            Product product = session.find(Product.class, productId);
            if (product == null) {
                return "Không tìm thấy sản phẩm";
            }

            if (product.getStock() <= 0) {
                return "Hết hàng";
            }

            product.setStock(product.getStock() - 1);

            Order order = new Order();
            order.setProductId(productId);
            order.setUserId(userId);
            order.setStatus("SUCCESS");
            session.persist(order);
            session.flush();

            return "Tạo đơn hàng thành công và đã trừ tồn kho";
        } catch (OptimisticLockException | StaleObjectStateException e) {
            return "Hệ thống đang bận, vui lòng thử lại sau";
        } catch (Exception e) {
            return "Hệ thống đang bận, vui lòng thử lại sau";
        }
    }
}
