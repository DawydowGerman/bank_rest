package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface CardJPARepository extends JpaRepository<Card, Long> {
    @Query(value = "SELECT EXISTS(SELECT 1 FROM cards WHERE card_number = :cardNumber)", nativeQuery = true)
    boolean existsByCardNumber(@Param("cardNumber") String cardNumber);

    @Query(value = "SELECT * FROM cards WHERE card_number = :cardNumber", nativeQuery = true)
    Optional<Card> getByCardNumber(@Param("cardNumber") String cardNumber);

    @Query(value = "SELECT * FROM cards", nativeQuery = true)
    Optional<List<Card>> getAllCards();

    @Query(value = "SELECT * FROM cards WHERE user_id = :userId ORDER BY id OFFSET :from LIMIT :size", nativeQuery = true)
    Optional<List<Card>> getAllCardsByUserId(@Param("userId") Long userId, @Param("from") int from, @Param("size") int size);

    @Modifying
    @Query(value = """
        UPDATE cards
        SET balance = CASE
            WHEN card_number = :fromCardNumber THEN balance - :amount
            WHEN card_number = :toCardNumber THEN balance + :amount
        END
        WHERE card_number IN (:fromCardNumber, :toCardNumber)
        AND (SELECT balance FROM cards WHERE card_number = :fromCardNumber) >= :amount
        AND status = 0
        """, nativeQuery = true)
    int transferBalance(@Param("fromCardNumber") String fromCardNumber,
                        @Param("toCardNumber") String toCardNumber,
                        @Param("amount") BigDecimal amount);

    @Query(value = "SELECT balance FROM cards " +
            "WHERE card_number = :cardNumber " +
            "AND status = 0", nativeQuery = true)
    Optional<BigDecimal> getBalanceByCardNumber(@Param("cardNumber") String cardNumber);
}