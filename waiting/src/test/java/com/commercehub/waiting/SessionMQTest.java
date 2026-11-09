package com.commercehub.waiting;

import com.commercehub.waiting.service.AdmissionCapacityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SessionMQTest {

    @Autowired
    private AdmissionCapacityManager capacityManager;

    @LocalServerPort
    private int port;

    @Test
    void waitingQueueTest() throws Exception {

        List<HttpClient> clients = new ArrayList<>();

        /* MQ에 120명 등록, 그 중 100개는 소비자가 발행하여 ACCEPTED 처리 */
        for (int i = 1; i <= 120; i++) {

            CookieManager cookieManager = new CookieManager(null, CookiePolicy.ACCEPT_ALL);

            /* register -> status -> complete를 호출해야 하므로 세션을 저장 */
            HttpClient client = HttpClient.newBuilder().cookieHandler(cookieManager).build();
            clients.add(client);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:" + port + "/waiting/register"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("--------------------------------------------------------------------------------------------");
            System.out.println(i + "번째 사용자: " + response.statusCode());
            System.out.println("--------------------------------------------------------------------------------------------");

        }

        await().atMost(Duration.ofSeconds(30)).until(() -> capacityManager.getAvailableCapacity() == 0);

        System.out.println("--------------------------------------------------------------------------------------------");
        System.out.println("COMPLETE 시작");
        System.out.println("--------------------------------------------------------------------------------------------");
        /* ACCEPTED된 사용자 중 20명이 COMPLETED 할 경우, */
        for (int i = 0; i < 20; i++) {

            System.out.println("--------------------------------------------------------------------------------------------");
            System.out.println(i + "번째 사용자 COMPLETE");
            System.out.println("--------------------------------------------------------------------------------------------");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:" + port + "/waiting/complete"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = clients.get(i).send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, response.statusCode());
        }


        /* 큐에 있는 20명이 ACCEPTED */
        await().atMost(Duration.ofSeconds(30))
                .until(() -> capacityManager.getAvailableCapacity() == 0);

        System.out.println("남은 자리: " + capacityManager.getAvailableCapacity());
    }

}