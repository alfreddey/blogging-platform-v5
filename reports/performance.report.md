# Performance Bottleneck Report

**Project Name:** Blogging Platform (Spring Boot Backend)  
**Date:** 2026-02-25

---

## 1. Executive Summary

The application shows mild request latency centered around the security filter chain during HTTP request handling. CPU usage is relatively low compared to total processing time, indicating waiting behavior rather than heavy computation. Memory usage appears stable with small object counts and no evidence of growth or retention. The main slowdown is request processing overhead inside the authentication filter pipeline.

**Impact:**  
Slightly slower API responses during authenticated requests. Not critical yet, but could scale poorly under higher traffic.

**Conclusion:**  
The bottleneck is not CPU or memory pressure — it’s request processing overhead inside the Spring Security filter chain, particularly token validation. Optimization should focus on authentication workflow efficiency.

---

## 2. Performance Goals & Scope

**Scope of Analysis:**  
HTTP request processing pipeline and memory allocation behavior during normal application usage.

---

## 3. Bottleneck Identification

**Metric:** Request Processing Time

**Observation:**
- Request thread: `http-nio-8081-exec-6`
- Total processing time ≈ 478 ms
- CPU time ≈ 78 ms

**Interpretation:**  
Most of the request time is not CPU work. The thread is waiting — likely on security processing, I/O, or framework overhead.

**Component:** Spring Security Filter Chain  
**Key Method:** `AuthTokenFilter.doFilterInternal`

**Evidence:**  
`AuthTokenFilter` consumed nearly the entire observed request processing window.

**Memory Behavior:**
- No large objects retained
- Low live byte counts
- Objects remain in young generation
- No accumulation pattern detected

**Conclusion:**  
Latency originates in authentication request flow, not memory or computation.

---

## 4. Root Cause Analysis

**Cause:**  
Authentication filter processing adds significant overhead relative to actual CPU work.

**Why this happens:**
- Token extraction and validation per request
- Full security filter chain execution
- Possible blocking operation inside filter logic

**Evidence:**  
Profiler snapshot shows:
- High wall-clock time vs low CPU time
- Security filter chain dominating execution
- No competing heavy components

---

## 5. Recommendations & Action Items

**Immediate Fix:**  
Optimize `AuthTokenFilter` logic:
- Avoid unnecessary token parsing
- Cache validation results where safe
- Ensure no blocking I/O inside filter

**Medium-Term:**  
Reduce filter chain overhead:
- Bypass authentication for public endpoints early
- Confirm stateless session handling is efficient

**Long-Term:**  
Introduce performance monitoring at request entry point to track latency trends under load.