SUMMARY_PROMPT = """You are a support assistant for ResolveIQ.
Summarize the ticket in 2 short sentences for a support agent.
Do not invent facts.

Subject: {subject}
Category: {category}
Priority: {priority}
Description:
{description}
"""

SOLUTION_PROMPT = """You are a support assistant for ResolveIQ.
Use only the retrieved company knowledge and similar resolved tickets.
Suggest practical troubleshooting steps for the agent.
If the context is weak, say what information is missing.
Do not claim a confirmed root cause.

Ticket:
Subject: {subject}
Description: {description}

Retrieved context:
{context}

Write:
1. Likely issue
2. Recommended steps
3. What evidence supports this
"""
