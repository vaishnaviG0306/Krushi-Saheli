
package com.krushisaheli.employment.review;

import com.krushisaheli.employment.application.JobApplication;
import com.krushisaheli.employment.application.JobApplicationRepository;
import com.krushisaheli.employment.completion.EmploymentCompletion;
import com.krushisaheli.employment.completion.EmploymentCompletionRepository;
import com.krushisaheli.employment.completion.EmploymentCompletionStatus;
import com.krushisaheli.identity.entity.User;
import com.krushisaheli.identity.enums.Role;
import com.krushisaheli.identity.repository.UserRepository;
import com.krushisaheli.marketplace.entity.Job;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    private static final String FARMER_EMAIL = "farmer@test.com";
    private static final String WORKER_EMAIL = "worker@test.com";

    private static final Long FARMER_ID = 10L;
    private static final Long WORKER_ID = 20L;
    private static final Long APPLICATION_ID = 30L;
    private static final Long JOB_ID = 40L;
    private static final Long REVIEW_ID = 50L;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private EmploymentCompletionRepository completionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReviewService reviewService;

    private CreateReviewRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new CreateReviewRequest(
                APPLICATION_ID,
                5,
                "Excellent work and professional behaviour"
        );
    }

    // ---------------------------------------------------------
    // AUTHENTICATION HELPERS
    // ---------------------------------------------------------

    private User authenticateFarmer() {
        User farmer = mock(User.class);

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(farmer));

        when(farmer.getRoles())
                .thenReturn(Set.of(Role.FARMER));

        return farmer;
    }

    private User authenticateFarmerWithId() {
        User farmer = authenticateFarmer();

        when(farmer.getId()).thenReturn(FARMER_ID);

        return farmer;
    }

    private User authenticateFarmerForResponse() {
        User farmer = authenticateFarmerWithId();

        when(farmer.getFullName()).thenReturn("Test Farmer");

        return farmer;
    }

    private User authenticateWorker() {
        User worker = mock(User.class);

        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));

        when(worker.getRoles())
                .thenReturn(Set.of(Role.WORKER));

        return worker;
    }

    private User authenticateWorkerWithId() {
        User worker = authenticateWorker();

        when(worker.getId()).thenReturn(WORKER_ID);

        return worker;
    }

    private User authenticateWorkerForResponse() {
        User worker = authenticateWorkerWithId();

        when(worker.getFullName()).thenReturn("Test Worker");

        return worker;
    }

    // ---------------------------------------------------------
    // APPLICATION HELPERS
    // ---------------------------------------------------------

    private JobApplication stubFarmerApplicationMinimal() {
        JobApplication application = mock(JobApplication.class);

        when(application.getId()).thenReturn(APPLICATION_ID);

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(Optional.of(application));

        return application;
    }

    private JobApplication stubFarmerApplicationForResponse() {
        JobApplication application = stubFarmerApplicationMinimal();

        Job job = mock(Job.class);
        User worker = mock(User.class);

        when(application.getJob()).thenReturn(job);
        when(application.getWorker()).thenReturn(worker);

        when(job.getId()).thenReturn(JOB_ID);
        when(job.getTitle()).thenReturn("Wheat Harvesting");

        when(worker.getId()).thenReturn(WORKER_ID);
        when(worker.getFullName()).thenReturn("Test Worker");

        return application;
    }

    private JobApplication stubWorkerApplicationMinimal() {
        JobApplication application = mock(JobApplication.class);

        when(application.getId()).thenReturn(APPLICATION_ID);

        when(applicationRepository.findByIdAndWorker_Id(
                APPLICATION_ID,
                WORKER_ID
        )).thenReturn(Optional.of(application));

        return application;
    }

    private JobApplication stubWorkerApplicationForResponse() {
        JobApplication application = stubWorkerApplicationMinimal();

        Job job = mock(Job.class);
        User farmer = mock(User.class);

        when(application.getJob()).thenReturn(job);

        when(job.getId()).thenReturn(JOB_ID);
        when(job.getTitle()).thenReturn("Wheat Harvesting");
        when(job.getFarmer()).thenReturn(farmer);

        when(farmer.getId()).thenReturn(FARMER_ID);
        when(farmer.getFullName()).thenReturn("Test Farmer");

        return application;
    }

    private void stubCompletedEmployment() {
        EmploymentCompletion completion =
                mock(EmploymentCompletion.class);

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(completion));

        when(completion.getStatus())
                .thenReturn(EmploymentCompletionStatus.COMPLETED);
    }

    // ---------------------------------------------------------
    // REVIEW RESPONSE HELPER
    // ---------------------------------------------------------

    private Review stubReviewForResponse(ReviewType reviewType) {
        Review review = mock(Review.class);

        JobApplication application = mock(JobApplication.class);
        Job job = mock(Job.class);

        User reviewer = mock(User.class);
        User reviewee = mock(User.class);

        when(review.getApplication()).thenReturn(application);

        when(application.getId()).thenReturn(APPLICATION_ID);
        when(application.getJob()).thenReturn(job);

        when(job.getId()).thenReturn(JOB_ID);
        when(job.getTitle()).thenReturn("Wheat Harvesting");

        when(review.getReviewer()).thenReturn(reviewer);
        when(reviewer.getId()).thenReturn(FARMER_ID);
        when(reviewer.getFullName()).thenReturn("Test Farmer");

        when(review.getReviewee()).thenReturn(reviewee);
        when(reviewee.getId()).thenReturn(WORKER_ID);
        when(reviewee.getFullName()).thenReturn("Test Worker");

        when(review.getReviewType()).thenReturn(reviewType);
        when(review.getRating()).thenReturn(5);
        when(review.getComment()).thenReturn("Excellent work");

        return review;
    }

    // ---------------------------------------------------------
    // CREATE REVIEW TESTS
    // ---------------------------------------------------------

    @Test
    void createReviewSuccessfullyAsFarmer() {
        User farmer = authenticateFarmerForResponse();

        JobApplication application =
                stubFarmerApplicationForResponse();

        stubCompletedEmployment();

        when(reviewRepository.existsByApplication_IdAndReviewer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(false);

        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReviewResponse response =
                reviewService.createReview(
                        validRequest,
                        FARMER_EMAIL
                );

        assertNotNull(response);
        assertEquals(APPLICATION_ID, response.applicationId());
        assertEquals(JOB_ID, response.jobId());
        assertEquals("Wheat Harvesting", response.jobTitle());
        assertEquals(FARMER_ID, response.reviewerId());
        assertEquals(WORKER_ID, response.revieweeId());
        assertEquals(ReviewType.WORKER_REVIEW, response.reviewType());
        assertEquals(5, response.rating());
        assertEquals(
                validRequest.comment(),
                response.comment()
        );

        ArgumentCaptor<Review> captor =
                ArgumentCaptor.forClass(Review.class);

        verify(reviewRepository).save(captor.capture());

        Review savedReview = captor.getValue();

        assertSame(application, savedReview.getApplication());
        assertSame(farmer, savedReview.getReviewer());
        assertEquals(ReviewType.WORKER_REVIEW, savedReview.getReviewType());
        assertEquals(5, savedReview.getRating());
        assertEquals(validRequest.comment(), savedReview.getComment());
    }

    @Test
    void createReviewSuccessfullyAsWorker() {
        User worker = authenticateWorkerForResponse();

        JobApplication application =
                stubWorkerApplicationForResponse();

        stubCompletedEmployment();

        when(reviewRepository.existsByApplication_IdAndReviewer_Id(
                APPLICATION_ID,
                WORKER_ID
        )).thenReturn(false);

        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReviewResponse response =
                reviewService.createReview(
                        validRequest,
                        WORKER_EMAIL
                );

        assertNotNull(response);
        assertEquals(FARMER_ID, response.revieweeId());
        assertEquals(WORKER_ID, response.reviewerId());
        assertEquals(ReviewType.FARMER_REVIEW, response.reviewType());

        ArgumentCaptor<Review> captor =
                ArgumentCaptor.forClass(Review.class);

        verify(reviewRepository).save(captor.capture());

        Review savedReview = captor.getValue();

        assertSame(worker, savedReview.getReviewer());
        assertEquals(ReviewType.FARMER_REVIEW, savedReview.getReviewType());
        assertEquals(5, savedReview.getRating());
    }

    @Test
    void createReviewRejectsUnknownUser() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals("User not found", exception.getMessage());

        verifyNoInteractions(applicationRepository);
        verifyNoInteractions(reviewRepository);
    }

    @Test
    void createReviewRejectsUnauthorizedFarmerApplication() {
        authenticateFarmerWithId();

        when(applicationRepository.findByIdAndJob_Farmer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Application not found or access denied",
                exception.getMessage()
        );

        verifyNoInteractions(completionRepository);
        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    void createReviewRejectsUnauthorizedWorkerApplication() {
        authenticateWorkerWithId();

        when(applicationRepository.findByIdAndWorker_Id(
                APPLICATION_ID,
                WORKER_ID
        )).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        validRequest,
                        WORKER_EMAIL
                )
        );

        assertEquals(
                "Application not found or access denied",
                exception.getMessage()
        );

        verifyNoInteractions(completionRepository);
        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    void createReviewRejectsMissingCompletionRecord() {
        authenticateFarmerWithId();

        stubFarmerApplicationMinimal();

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Employment completion record not found",
                exception.getMessage()
        );

        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    void createReviewRejectsIncompleteEmployment() {
        authenticateFarmerWithId();

        stubFarmerApplicationMinimal();

        EmploymentCompletion completion =
                mock(EmploymentCompletion.class);

        when(completionRepository.findByApplication_Id(APPLICATION_ID))
                .thenReturn(Optional.of(completion));

        when(completion.getStatus())
                .thenReturn(EmploymentCompletionStatus.FARMER_CONFIRMED);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Reviews are allowed only after employment is completed",
                exception.getMessage()
        );

        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    void createReviewRejectsDuplicateReview() {
        authenticateFarmerWithId();

        stubFarmerApplicationMinimal();

        stubCompletedEmployment();

        when(reviewRepository.existsByApplication_IdAndReviewer_Id(
                APPLICATION_ID,
                FARMER_ID
        )).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "You have already reviewed this employment",
                exception.getMessage()
        );

        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    void createReviewRejectsAdminRole() {
        User admin = mock(User.class);

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(admin));

        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        validRequest,
                        FARMER_EMAIL
                )
        );

        assertEquals(
                "Only farmers and workers can submit reviews",
                exception.getMessage()
        );

        verifyNoInteractions(applicationRepository);
        verifyNoInteractions(completionRepository);
        verifyNoInteractions(reviewRepository);
    }

    // ---------------------------------------------------------
    // RECEIVED REVIEWS TESTS
    // ---------------------------------------------------------

    @Test
    void getMyReceivedReviewsSuccessfully() {
        authenticateFarmerWithId();

        Review review = stubReviewForResponse(
                ReviewType.WORKER_REVIEW
        );

        when(reviewRepository
                .findByReviewee_IdOrderByCreatedAtDesc(FARMER_ID))
                .thenReturn(List.of(review));

        List<ReviewResponse> responses =
                reviewService.getMyReceivedReviews(FARMER_EMAIL);

        assertEquals(1, responses.size());
        assertEquals(5, responses.get(0).rating());
        assertEquals(
                ReviewType.WORKER_REVIEW,
                responses.get(0).reviewType()
        );
    }

    @Test
    void getMyReceivedReviewsReturnsEmptyList() {
        authenticateFarmerWithId();

        when(reviewRepository
                .findByReviewee_IdOrderByCreatedAtDesc(FARMER_ID))
                .thenReturn(List.of());

        List<ReviewResponse> responses =
                reviewService.getMyReceivedReviews(FARMER_EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getMyReceivedReviewsRejectsUnknownUser() {
        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.getMyReceivedReviews(FARMER_EMAIL)
        );

        assertEquals("User not found", exception.getMessage());

        verifyNoInteractions(reviewRepository);
    }

    @Test
    void getMyReceivedReviewsRejectsAdminRole() {
        User admin = mock(User.class);

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(admin));

        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.getMyReceivedReviews(FARMER_EMAIL)
        );

        assertEquals(
                "Only farmers and workers can access reviews",
                exception.getMessage()
        );

        verifyNoInteractions(reviewRepository);
    }

    // ---------------------------------------------------------
    // SUBMITTED REVIEWS TESTS
    // ---------------------------------------------------------

    @Test
    void getMySubmittedReviewsSuccessfully() {
        authenticateWorkerWithId();

        Review review = stubReviewForResponse(
                ReviewType.FARMER_REVIEW
        );

        when(reviewRepository
                .findByReviewer_IdOrderByCreatedAtDesc(WORKER_ID))
                .thenReturn(List.of(review));

        List<ReviewResponse> responses =
                reviewService.getMySubmittedReviews(WORKER_EMAIL);

        assertEquals(1, responses.size());
        assertEquals(5, responses.get(0).rating());
        assertEquals(
                ReviewType.FARMER_REVIEW,
                responses.get(0).reviewType()
        );
    }

    @Test
    void getMySubmittedReviewsReturnsEmptyList() {
        authenticateWorkerWithId();

        when(reviewRepository
                .findByReviewer_IdOrderByCreatedAtDesc(WORKER_ID))
                .thenReturn(List.of());

        List<ReviewResponse> responses =
                reviewService.getMySubmittedReviews(WORKER_EMAIL);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getMySubmittedReviewsRejectsUnknownUser() {
        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.getMySubmittedReviews(WORKER_EMAIL)
        );

        assertEquals("User not found", exception.getMessage());

        verifyNoInteractions(reviewRepository);
    }

    @Test
    void getMySubmittedReviewsRejectsAdminRole() {
        User admin = mock(User.class);

        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(admin));

        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.getMySubmittedReviews(WORKER_EMAIL)
        );

        assertEquals(
                "Only farmers and workers can access reviews",
                exception.getMessage()
        );

        verifyNoInteractions(reviewRepository);
    }

    // ---------------------------------------------------------
    // AVERAGE RATING TESTS
    // ---------------------------------------------------------

    @Test
    void getMyAverageRatingSuccessfully() {
        authenticateFarmerWithId();

        when(reviewRepository.findAverageRatingByRevieweeId(FARMER_ID))
                .thenReturn(4.5);

        Double average =
                reviewService.getMyAverageRating(FARMER_EMAIL);

        assertEquals(4.5, average);
    }

    @Test
    void getMyAverageRatingReturnsZeroWhenNoReviewsExist() {
        authenticateFarmerWithId();

        when(reviewRepository.findAverageRatingByRevieweeId(FARMER_ID))
                .thenReturn(null);

        Double average =
                reviewService.getMyAverageRating(FARMER_EMAIL);

        assertEquals(0.0, average);
    }

    @Test
    void getMyAverageRatingRejectsAdminRole() {
        User admin = mock(User.class);

        when(userRepository.findByEmail(FARMER_EMAIL))
                .thenReturn(Optional.of(admin));

        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.getMyAverageRating(FARMER_EMAIL)
        );

        assertEquals(
                "Only farmers and workers can access reviews",
                exception.getMessage()
        );

        verifyNoInteractions(reviewRepository);
    }

    // ---------------------------------------------------------
    // REVIEW COUNT TESTS
    // ---------------------------------------------------------

    @Test
    void getMyReviewCountSuccessfully() {
        authenticateWorkerWithId();

        when(reviewRepository.countByReviewee_Id(WORKER_ID))
                .thenReturn(12L);

        long count =
                reviewService.getMyReviewCount(WORKER_EMAIL);

        assertEquals(12L, count);
    }

    @Test
    void getMyReviewCountReturnsZeroWhenNoReviewsExist() {
        authenticateWorkerWithId();

        when(reviewRepository.countByReviewee_Id(WORKER_ID))
                .thenReturn(0L);

        long count =
                reviewService.getMyReviewCount(WORKER_EMAIL);

        assertEquals(0L, count);
    }

    @Test
    void getMyReviewCountRejectsAdminRole() {
        User admin = mock(User.class);

        when(userRepository.findByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(admin));

        when(admin.getRoles()).thenReturn(Set.of(Role.ADMIN));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.getMyReviewCount(WORKER_EMAIL)
        );

        assertEquals(
                "Only farmers and workers can access reviews",
                exception.getMessage()
        );

        verifyNoInteractions(reviewRepository);
    }
}
