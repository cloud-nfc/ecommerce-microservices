package com.github.cloud_nfc.notification_service_v2.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.cloud_nfc.notification_service_v2.entity.ProcessedOrders;
import com.github.cloud_nfc.notification_service_v2.order.event.OrderPlacedEvent;
import com.github.cloud_nfc.notification_service_v2.repository.ProcessedOrdersRepo;

@Service
public class NotificationService {
	
	private final Logger log = LoggerFactory.getLogger(NotificationService.class);
	private final JavaMailSender javaMailSender;
	private final ProcessedOrdersRepo processedOrderRepo;
	
	@Autowired
	public NotificationService(JavaMailSender javaMailSender, ProcessedOrdersRepo processedOrderRepo) {
		this.javaMailSender = javaMailSender;
		this.processedOrderRepo = processedOrderRepo;
	}

	@Transactional
	@KafkaListener(topics = "order-placed")
	public void listen(OrderPlacedEvent orderPlacedEvent) {
		log.info("Got Meessage from order-placed topic {}", orderPlacedEvent);
		
		// prepare email for customer
        MimeMessagePreparator messagePreparator = mimeMessage -> {
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage);
            messageHelper.setFrom("orders@email.com");
            messageHelper.setTo(orderPlacedEvent.getEmail());
            messageHelper.setSubject(String.format("Your Order with OrderNumber %d is placed successfully", orderPlacedEvent.getOrderId()));
            messageHelper.setText(String.format("""
                            Hi

                            Your order with order number %d was placed successfully.
                            
                            Kind Regards,
                            E-Commerce Team
                            """,
                    orderPlacedEvent.getOrderId()));
        };
    	ProcessedOrders processedOrders = new ProcessedOrders();
    	processedOrders.setOrderId(orderPlacedEvent.getOrderId());
    	processedOrders.setEmail(orderPlacedEvent.getEmail());
        try {
        	processedOrderRepo.saveAndFlush(processedOrders); // will fail if duplicate
            javaMailSender.send(messagePreparator);
            log.info("Order Notifcation email sent successfully for orderId={}", orderPlacedEvent.getOrderId());
        } 
        catch (MailException ex) {
            log.error("Exception occurred when sending mail");
            throw ex;
        }
        // When you catch an exception without throwing it, the transaction commits
        // only if the exception is not thrown by the database layer. DataIntegrityViolationException is
        // thrown in the database layer and hence this transaction method gets marked with Rollback and 
        // throws UnexpectedRollbackException so nothing will ever get committed here.
        catch (DataIntegrityViolationException ex) {
        	// duplicate order_id → already processed
        	log.error("Order id {} had already been processed", orderPlacedEvent.getOrderId());
        }
	}
/*	
	@Transactional
	@KafkaListener(topics = "order-placed")
	public void listen(OrderPlacedEvent orderPlacedEvent) {
		log.info("Got Meessage from order-placed topic {}", orderPlacedEvent);
		
		//send email to customer
		
    	ProcessedOrders processedOrders = new ProcessedOrders();
    	processedOrders.setOrderId(13L);
    	processedOrders.setEmail(orderPlacedEvent.getEmail());
        try {
        	processedOrderRepo.saveAndFlush(processedOrders); // will fail if duplicate
            log.info("Order Notifcation email sent successfully!");
        } 
        // When you catch an exception without throwing it the transaction commits
        // However, nothing is committed here because the insert failed
        catch (DataIntegrityViolationException ex) {
        	// // duplicate order_id → already processed
        	log.error("Order id {} had already been processed", orderPlacedEvent.getOrderId());
        	return;
        }
	}
*/
}
