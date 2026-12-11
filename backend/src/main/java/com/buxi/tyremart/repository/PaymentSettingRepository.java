package com.buxi.tyremart.repository;

import com.buxi.tyremart.entity.PaymentSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentSettingRepository extends JpaRepository<PaymentSetting, Short> {
}
