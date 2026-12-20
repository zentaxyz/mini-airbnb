package com.airbnbmini.client.review;

import com.airbnbmini.client.core.ApiClient;
import com.airbnbmini.client.core.ApiClientException;
import com.airbnbmini.client.review.model.ReviewItem;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Map;

public class ReviewApiService {

    private final ApiClient api = ApiClient.getInstance();

    public List<ReviewItem> listByRoom(Long roomId) throws ApiClientException {
        return api.get("/api/rooms/" + roomId + "/reviews", new TypeReference<>() {});
    }

    public ReviewItem createReview(Long roomId, int rating, String comment) throws ApiClientException {
        Map<String, Object> body = Map.of("rating", rating, "comment", comment);
        return api.post("/api/rooms/" + roomId + "/reviews", body, ReviewItem.class);
    }

    public void deleteReview(Long reviewId) throws ApiClientException {
        api.delete("/api/reviews/" + reviewId);
    }
}
