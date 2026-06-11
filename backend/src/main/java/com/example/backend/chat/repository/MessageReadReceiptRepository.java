package com.example.backend.chat.repository;

import com.example.backend.chat.entity.MessageReadReceipt;
import com.example.backend.chat.entity.MessageReadReceipt.ReceiptId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageReadReceiptRepository extends JpaRepository<MessageReadReceipt, ReceiptId> {
}
