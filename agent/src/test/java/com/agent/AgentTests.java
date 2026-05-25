package com.agent;

import com.agent.agent.AgentRunner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AgentTests {
    @Autowired AgentRunner runner;

    @Test void test1_inv1001_blocked() { assertTrue(runner.run("Check INV-1001").getFinalAnswer().contains("blocked")); }
    @Test void test2_inv1002_pending() { assertTrue(runner.run("Check INV-1002").getFinalAnswer().contains("pending")); }
    @Test void test3_inv1003_paid() { assertTrue(runner.run("Check INV-1003").getFinalAnswer().contains("paid")); }
    @Test void test4_inv9999_not_found() { assertTrue(runner.run("Check INV-9999").getFinalAnswer().contains("not found")); }
    @Test void test5_missing_id() { assertTrue(runner.run("Check invoice").getFinalAnswer().contains("Please provide invoice ID")); }
    @Test void test6_policy_failure() {
        // Simulated via invalid block reason in mock
        var res = runner.run("Check INV-1004 with invalid policy");
        assertTrue(res.getFinalAnswer().contains("unavailable"));
    }
    @Test void test7_invabc_format() { assertTrue(runner.run("Check INV-abc").getFinalAnswer().contains("Invalid invoice ID format")); }
    @Test void test8_inv1003_lowercase() { assertTrue(runner.run("Check inv-1003").getFinalAnswer().contains("paid")); }
    @Test void test9_empty() { assertTrue(runner.run("").getFinalAnswer().contains("Please input your request")); }
    @Test void test10_inv1003_extra_spaces() { assertTrue(runner.run("Check    inv-1003   ").getFinalAnswer().contains("paid")); }
    @Test void test11_inv1005_po_not_found() { assertTrue(runner.run("Check inv-1005").getFinalAnswer().contains("PO not found")); }
}