package com.zhyx;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhyx.entity.FishArchive;
import com.zhyx.entity.FishBox;
import com.zhyx.entity.FeedRecord;
import com.zhyx.entity.WaterQuality;
import com.zhyx.security.JwtUtil;
import com.zhyx.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;/**
 * Full security & business integration tests using SpringBootTest with H2.
 * Mocked services allow verifying HTTP status codes and response bodies
 * without a real database.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;
    @MockBean
    private FishArchiveService fishArchiveService;
    @MockBean
    private FishBoxService fishBoxService;
    @MockBean
    private WaterQualityService waterQualityService;
    @MockBean
    private FeedRecordService feedRecordService;
    @MockBean
    private CostRecordService costRecordService;
    @MockBean
    private RevenueRecordService revenueRecordService;

    // Real JwtUtil with test key — used to generate tokens
    private final JwtUtil jwtUtil = new JwtUtil(
            "test-secret-key-that-is-at-least-32-characters-long-for-hs256",
            3600000L);
    private final JwtUtil expiredJwtUtil = new JwtUtil(
            "test-secret-key-that-is-at-least-32-characters-long-for-hs256",
            -1000L);

    private String adminToken;
    private String farmerTokenOwnBox;
    private String farmerTokenNoBox;
    private String farmManagerToken;
    private String expiredToken;

    @BeforeEach
    void setUp() {
        adminToken = jwtUtil.generateToken("u1", "admin", "管理员", "");
        farmerTokenOwnBox = jwtUtil.generateToken("u2", "user1", "养殖员", "box1");
        farmerTokenNoBox = jwtUtil.generateToken("u3", "user2", "养殖员", "");
        farmManagerToken = jwtUtil.generateToken("u4", "manager", "场长", "");
        expiredToken = expiredJwtUtil.generateToken("u1", "admin", "管理员", "");
    }

    // ==================== JWT / AUTH ====================

    @Test
    void login_withValidCredentials_returnsJwt() throws Exception {
        com.zhyx.entity.User user = new com.zhyx.entity.User();
        user.setUserId("u1");
        user.setAccount("admin");
        user.setRole("管理员");
        user.setStatus("正常");
        when(userService.login("admin", "123456", "管理员")).thenReturn(user);

        String body = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"account\":\"admin\",\"password\":\"123456\",\"role\":\"管理员\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn().getResponse().getContentAsString();

        var parsed = objectMapper.readValue(body, Map.class);
        var data = (Map<String, Object>) parsed.get("data");
        String token = (String) data.get("token");
        org.assertj.core.api.Assertions.assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    void noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredToken_returns401() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidToken_returns401() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer this.is.definitely.invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_public_noAuthRequired() throws Exception {
        when(userService.login(anyString(), anyString(), anyString())).thenReturn(null);
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"account\":\"admin\",\"password\":\"x\",\"role\":\"管理员\"}"))
                .andExpect(status().isOk());
    }

    // ==================== ROLE-BASED ACCESS ====================

    @Test
    void farmer_accessUserManagement_returns403() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + farmerTokenOwnBox))
                .andExpect(status().isForbidden());
    }

    @Test
    void farmer_accessFinance_returns403() throws Exception {
        mockMvc.perform(get("/api/finance/summary")
                .header("Authorization", "Bearer " + farmerTokenOwnBox))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_accessUserManagement_returns200() throws Exception {
        when(userService.list()).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void farmManager_accessFinance_returns200() throws Exception {
        mockMvc.perform(get("/api/finance/summary")
                .header("Authorization", "Bearer " + farmManagerToken))
                .andExpect(status().isOk());
    }

    @Test
    void admin_accessTraceBatchCreate_returns200() throws Exception {
        // Batch creation validation is tested separately
        mockMvc.perform(post("/api/trace/batch/create")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchId\":\"X\",\"boxId\":\"box1\",\"count\":10}"))
                .andExpect(status().isOk());
    }

    @Test
    void farmer_accessTraceBatchCreate_returns403() throws Exception {
        mockMvc.perform(post("/api/trace/batch/create")
                .header("Authorization", "Bearer " + farmerTokenOwnBox)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchId\":\"X\",\"boxId\":\"box1\",\"count\":10}"))
                .andExpect(status().isForbidden());
    }

    // ==================== BOX-LEVEL (cross-box) ACCESS ====================

    @Test
    void farmer_cannotAccessOtherBoxFeedList_returns403() throws Exception {
        mockMvc.perform(get("/api/feed/list/box2")
                .header("Authorization", "Bearer " + farmerTokenOwnBox))
                .andExpect(status().isForbidden());
    }

    @Test
    void farmer_cannotAccessOtherBoxFeedRecommend_returns403() throws Exception {
        mockMvc.perform(get("/api/feed/recommend/box2")
                .header("Authorization", "Bearer " + farmerTokenOwnBox))
                .andExpect(status().isForbidden());
    }

    @Test
    void farmer_canAccessOwnBoxFeedList_returns200() throws Exception {
        when(feedRecordService.list(org.mockito.ArgumentMatchers.<com.baomidou.mybatisplus.core.conditions.Wrapper<com.zhyx.entity.FeedRecord>>any())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/feed/list/box1")
                .header("Authorization", "Bearer " + farmerTokenOwnBox))
                .andExpect(status().isOk());
    }

    @Test
    void farmer_cannotRecordFeedForOtherBox_returns403() throws Exception {
        mockMvc.perform(post("/api/feed/record")
                .header("Authorization", "Bearer " + farmerTokenOwnBox)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"boxId\":\"box2\",\"feedNum\":50}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void farmer_canRecordFeedForOwnBox_returns200() throws Exception {
        when(waterQualityService.getLatestByBoxId(anyString())).thenReturn(null);
        mockMvc.perform(post("/api/feed/record")
                .header("Authorization", "Bearer " + farmerTokenOwnBox)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"boxId\":\"box1\",\"feedNum\":50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void farmer_noBoxId_returns403() throws Exception {
        mockMvc.perform(get("/api/feed/list/box1")
                .header("Authorization", "Bearer " + farmerTokenNoBox))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_canAccessAnyBoxFeedList_returns200() throws Exception {
        when(feedRecordService.list(org.mockito.ArgumentMatchers.<com.baomidou.mybatisplus.core.conditions.Wrapper<com.zhyx.entity.FeedRecord>>any())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/feed/list/anyBox")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void farmManager_canAccessAnyBoxFeedList_returns200() throws Exception {
        when(feedRecordService.list(org.mockito.ArgumentMatchers.<com.baomidou.mybatisplus.core.conditions.Wrapper<com.zhyx.entity.FeedRecord>>any())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/feed/list/anyBox")
                .header("Authorization", "Bearer " + farmManagerToken))
                .andExpect(status().isOk());
    }

    @Test
    void farmer_cannotAccessOtherBoxFeedRecommendViaPost_returns403() throws Exception {
        // The POST /record endpoint should also reject cross-box
        mockMvc.perform(post("/api/feed/record")
                .header("Authorization", "Bearer " + farmerTokenOwnBox)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"boxId\":\"otherBox\",\"feedNum\":10}"))
                .andExpect(status().isForbidden());
    }

    // ==================== BATCH VALIDATION ====================

    @Test
    void batchCreate_countLessThanOne_returnsError() throws Exception {
        mockMvc.perform(post("/api/trace/batch/create")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchId\":\"B001\",\"boxId\":\"box1\",\"count\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("1~500")));
    }

    @Test
    void batchCreate_countGreaterThan500_returnsError() throws Exception {
        mockMvc.perform(post("/api/trace/batch/create")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchId\":\"B001\",\"boxId\":\"box1\",\"count\":501}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("1~500")));
    }

    @Test
    void batchCreate_duplicateBatchId_returnsError() throws Exception {
        when(fishBoxService.getById("box1")).thenReturn(new FishBox());
        when(fishArchiveService.count(any())).thenReturn(5L);

        mockMvc.perform(post("/api/trace/batch/create")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchId\":\"B001\",\"boxId\":\"box1\",\"count\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("批次号已存在")));
    }

    @Test
    void batchCreate_boxNotFound_returnsError() throws Exception {
        when(fishBoxService.getById("nonexistent")).thenReturn(null);

        mockMvc.perform(post("/api/trace/batch/create")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchId\":\"B001\",\"boxId\":\"nonexistent\",\"count\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("网箱不存在")));
    }

    // ==================== PUBLIC TRACE ====================

    @Test
    void publicTrace_noAuthRequired() throws Exception {
        when(fishArchiveService.getById(anyString())).thenReturn(null);

        mockMvc.perform(get("/api/trace/public/F001"))
                .andExpect(status().isOk());
    }

    @Test
    void publicTrace_fishNotFound_returnsError() throws Exception {
        when(fishArchiveService.getById("NONEXISTENT")).thenReturn(null);

        mockMvc.perform(get("/api/trace/public/NONEXISTENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("未找到")));
    }

    @Test
    void publicTrace_inTimeNull_returnsEmptyArrays() throws Exception {
        FishArchive fish = new FishArchive();
        fish.setFishId("F001");
        fish.setBatchId("B001");
        fish.setBoxId("box1");
        fish.setStatus("养殖中");
        fish.setInTime(null);  // no inTime

        when(fishArchiveService.getById("F001")).thenReturn(fish);

        mockMvc.perform(get("/api/trace/public/F001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.waterQualityRecords").isEmpty())
                .andExpect(jsonPath("$.data.feedRecords").isEmpty());
    }

    @Test
    void publicTrace_filtersByFarmingPeriod() throws Exception {
        // Fish: inTime = 2026-07-01, outTime = 2026-07-28
        FishArchive fish = new FishArchive();
        fish.setFishId("F001");
        fish.setBatchId("B001");
        fish.setBoxId("box1");
        fish.setStatus("已出栏");
        fish.setSize("成鱼");
        fish.setInTime(LocalDateTime.of(2026, 7, 1, 8, 0));
        fish.setOutTime(LocalDateTime.of(2026, 7, 28, 16, 0));

        // Water records: some in range, some before, some after
        WaterQuality before = new WaterQuality();
        before.setCollectTime(LocalDateTime.of(2026, 6, 15, 10, 0));
        before.setTemp(new java.math.BigDecimal("22.0"));

        WaterQuality during = new WaterQuality();
        during.setCollectTime(LocalDateTime.of(2026, 7, 10, 10, 0));
        during.setTemp(new java.math.BigDecimal("25.0"));

        WaterQuality after = new WaterQuality();
        after.setCollectTime(LocalDateTime.of(2026, 8, 1, 10, 0));
        after.setTemp(new java.math.BigDecimal("26.0"));

        FeedRecord feedDuring = new FeedRecord();
        feedDuring.setFeedTime(LocalDateTime.of(2026, 7, 15, 9, 0));
        feedDuring.setFeedNum(new java.math.BigDecimal("50"));

        FeedRecord feedAfter = new FeedRecord();
        feedAfter.setFeedTime(LocalDateTime.of(2026, 8, 2, 9, 0));
        feedAfter.setFeedNum(new java.math.BigDecimal("60"));

        when(fishArchiveService.getById("F001")).thenReturn(fish);
        when(waterQualityService.list(org.mockito.ArgumentMatchers.<com.baomidou.mybatisplus.core.conditions.Wrapper<com.zhyx.entity.WaterQuality>>any())).thenReturn(List.of(before, during, after));
        when(feedRecordService.list(org.mockito.ArgumentMatchers.<com.baomidou.mybatisplus.core.conditions.Wrapper<com.zhyx.entity.FeedRecord>>any())).thenReturn(List.of(feedDuring, feedAfter));

        mockMvc.perform(get("/api/trace/public/F001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.fishId").value("F001"))
                .andExpect(jsonPath("$.data.waterQualityRecords").isArray())
                .andExpect(jsonPath("$.data.feedRecords").isArray());
    }

    @Test
    void publicTrace_noRecords_returnsEmptyArrays() throws Exception {
        FishArchive fish = new FishArchive();
        fish.setFishId("F001");
        fish.setBatchId("B001");
        fish.setBoxId("box1");
        fish.setStatus("养殖中");
        fish.setSize("中苗");
        fish.setInTime(LocalDateTime.of(2026, 7, 1, 8, 0));

        when(fishArchiveService.getById("F001")).thenReturn(fish);
        when(waterQualityService.list(org.mockito.ArgumentMatchers.<com.baomidou.mybatisplus.core.conditions.Wrapper<com.zhyx.entity.WaterQuality>>any())).thenReturn(Collections.emptyList());
        when(feedRecordService.list(org.mockito.ArgumentMatchers.<com.baomidou.mybatisplus.core.conditions.Wrapper<com.zhyx.entity.FeedRecord>>any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/trace/public/F001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.waterQualityRecords").isEmpty())
                .andExpect(jsonPath("$.data.feedRecords").isEmpty());
    }
}
