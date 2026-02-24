#!/usr/bin/env python3
import re

# Read the sidebar.html file
with open('src/main/resources/templates/fragments/sidebar.html', 'r', encoding='utf-8') as f:
    content = f.read()

# Replace all occurrences of #strings.startsWith(#httpServletRequest.requestURI, with null-safe version
content = re.sub(
    r'#strings\.startsWith\(#httpServletRequest\.requestURI,',
    r'#httpServletRequest != null and #httpServletRequest.requestURI != null and #strings.startsWith(#httpServletRequest.requestURI,',
    content
)

# Also fix the direct #httpServletRequest.requestURI access in conditional expressions
content = re.sub(
    r'\$\{#strings\.startsWith\(#httpServletRequest\.requestURI,',
    r'${#httpServletRequest != null and #httpServletRequest.requestURI != null and #strings.startsWith(#httpServletRequest.requestURI,',
    content
)

# Write back to the file
with open('src/main/resources/templates/fragments/sidebar.html', 'w', encoding='utf-8') as f:
    f.write(content)

print("Fixed sidebar.html template")
