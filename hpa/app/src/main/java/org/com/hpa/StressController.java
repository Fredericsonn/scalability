package org.com.hpa;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

@RestController
public class StressController {

    @GetMapping("/stress")
    public String stress(
            @RequestParam(defaultValue = "20") int seconds,
            @RequestParam(defaultValue = "4") int threads
    ) throws InterruptedException {

        long end = System.currentTimeMillis() + seconds * 1000L;
        CountDownLatch latch = new CountDownLatch(threads);
        List<Thread> workers = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            Thread worker = new Thread(() -> {
                double result = 0;
                while (System.currentTimeMillis() < end) {
                    for (int i = 1; i < 2_000_000; i++) {
                        result += Math.sqrt(i) * Math.sin(i);
                    }
                }
                latch.countDown();
            });
            workers.add(worker);
            worker.start();
        }

        latch.await();
        return "Stress finished with " + threads + " threads for " + seconds + "s";
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}