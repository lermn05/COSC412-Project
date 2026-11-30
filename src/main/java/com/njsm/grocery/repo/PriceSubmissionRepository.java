package com.njsm.grocery.repo;
import com.njsm.grocery.model.PriceSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PriceSubmissionRepository extends JpaRepository<PriceSubmission,Long> { List<PriceSubmission> findByStatusOrderBySubmissionDateAsc(String status); List<PriceSubmission> findByUser_UserIDOrderBySubmissionDateDesc(Long userId); List<PriceSubmission> findByPriceRecord_PriceIDAndStatus(Long priceId,String status); Optional<PriceSubmission> findByUser_UserIDAndPriceRecord_PriceIDAndStatus(Long userId,Long priceId,String status); }