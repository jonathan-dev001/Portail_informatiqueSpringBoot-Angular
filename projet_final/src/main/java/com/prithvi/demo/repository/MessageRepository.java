package com.prithvi.demo.repository;

import com.prithvi.demo.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE m.senderUsername = :username ORDER BY m.sentAt ASC")
    List<Message> findMessagesBySenderUsername(@Param("username") String username);

    @Query("SELECT m FROM Message m WHERE (m.senderUsername = :senderUsername AND m.receiverUsername = :receiverUsername) OR (m.senderUsername = :receiverUsername AND m.receiverUsername = :senderUsername) ORDER BY m.sentAt ASC")
    List<Message> findMessagesBetweenUsers(@Param("senderUsername") String senderUsername,
            @Param("receiverUsername") String receiverUsername);

    @Query("SELECT DISTINCT m.senderUsername FROM Message m WHERE m.receiverUsername = :username " +
            "UNION " +
            "SELECT DISTINCT m.receiverUsername FROM Message m WHERE m.senderUsername = :username")
    List<String> findContactUsernames(@Param("username") String username);
}
