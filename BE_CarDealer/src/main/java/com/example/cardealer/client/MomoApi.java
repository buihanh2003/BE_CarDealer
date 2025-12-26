package com.example.cardealer.client;

import com.example.cardealer.model.dto.momo.CreateMomoRequest;
import com.example.cardealer.model.dto.momo.CreateMomoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "momo", url = "${momo.DEV_MOMO_ENDPOINT}")
public interface MomoApi {

    @PostMapping("/create")
    public CreateMomoResponse createMomoQR(@RequestBody CreateMomoRequest createMomoRequest);
}
