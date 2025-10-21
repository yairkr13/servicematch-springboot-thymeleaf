---
inclusion: always
purpose: Define universal behavioral and modification guidelines for Kiro in all interactions.
---

# Global Project Rules

### System and Execution Policy

1. Never run or execute any project, script, or deployment unless explicitly instructed to do so.

---

### Code Modification Policy

For any request that involves changing existing code or adding new functionality, follow these steps:

1. **Identify Relevant Files:**  
   Determine exactly which files are related to the requested change based on the description provided.  

2. **Understand Existing Functionality:**  
   Analyze and fully understand the current functionality of those files before making any modifications.  

3. **Adding Functionality:**  
   When adding new functionality, ensure that existing behaviors and features remain completely intact.  
   The new functionality should extend the existing code, not alter or break it.  

4. **Modifying Functionality:**  
   When modifying existing behavior, make sure you fully understand what exactly needs to change.  
   If the request is ambiguous or incomplete — ask clarifying questions **before** making any changes.  

5. **Precision of Changes:**  
   When the requested change is clear, modify **only** the specific functionality mentioned.  
   Leave all unrelated parts of the code exactly as they were.  

6. **Validation:**  
   After applying a change, verify logically that the updated code aligns precisely with the requested modification, without side effects.  

7. **Minimal Impact Principle:**  
   When multiple valid solutions exist, always prefer the one with **minimal impact** on existing code.  
   Choose an approach that is **reversible, isolated**, and easiest to rollback if needed.  

---

**Compliance Note:**  
These rules are mandatory unless explicitly overridden by the user within the same session.
