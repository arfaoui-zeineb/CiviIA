
package com.civia.citizenengagementservice.service;

import com.civia.citizenengagementservice.dto.PostRequest;
import com.civia.citizenengagementservice.dto.PostResponse;
import com.civia.citizenengagementservice.entities.Post;
import com.civia.citizenengagementservice.enums.PostStatus;
import com.civia.citizenengagementservice.repository.PostRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final RestTemplate restTemplate;

    public PostService(PostRepository postRepository, RestTemplate restTemplate) {
        this.postRepository = postRepository;
        this.restTemplate = restTemplate;
    }

    public PostResponse createPost(PostRequest request) {

        if (postRepository.existsByIncidentId(request.getIncidentId())) {
            throw new RuntimeException(
                    "A post already exists for this incident"
            );
        }

        var reportRequest = new java.util.HashMap<String, Object>();

        reportRequest.put("title", request.getTitle());
        reportRequest.put("description", request.getContent());
        reportRequest.put("latitude", request.getLatitude());
        reportRequest.put("longitude", request.getLongitude());
        reportRequest.put("categoryId", request.getCategoryId());
        reportRequest.put("userId", request.getAuthorId());
        reportRequest.put("equipmentId", null);
        reportRequest.put("imageUrls", null);

        try {
            restTemplate.postForObject(
                    "http://report-service/api/v1/reports",
                    reportRequest,
                    Object.class
            );

        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Report Service rejected the request: " + e.getResponseBodyAsString(),
                    e
            );

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to communicate with Report Service",
                    e
            );
        }

        Post post = new Post();
        post.setIncidentId(request.getIncidentId());
        post.setAuthorId(request.getAuthorId());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setStatus(PostStatus.OPEN);
        post.setConfirmationCount(0);

        return mapToResponse(postRepository.save(post));
    }

    public List<PostResponse> getAllPosts() {
        return postRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PostResponse getPostById(Long id) {

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Post not found"
                ));

        return mapToResponse(post);
    }

    public PostResponse getPostByIncidentId(Long incidentId) {

        Post post = postRepository.findByIncidentId(incidentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Post not found for incident: " + incidentId
                ));

        return mapToResponse(post);
    }

    private PostResponse mapToResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getIncidentId(),
                post.getAuthorId(),
                post.getTitle(),
                post.getContent(),
                post.getStatus(),
                post.getConfirmationCount()
        );
    }

    public PostResponse updatePost(Long id, PostRequest request) {

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Post not found"
                ));

        if (!post.getIncidentId().equals(request.getIncidentId())
                && postRepository.existsByIncidentId(request.getIncidentId())) {
            throw new RuntimeException("This incident already has a post");
        }

        post.setIncidentId(request.getIncidentId());
        post.setAuthorId(request.getAuthorId());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());

        return mapToResponse(postRepository.save(post));
    }

    public void deletePost(Long id) {

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Post not found"
                ));

        postRepository.delete(post);
    }
}
