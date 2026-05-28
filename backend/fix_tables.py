import glob, re

for filepath in glob.glob('src/main/resources/templates/*.html'):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    def repl(m):
        before = content[max(0, m.start()-50):m.start()]
        if 'table-wrapper' in before:
            return m.group(0)
        
        # Avoid wrapping JS-injected tables inside strings (e.g. modals)
        if 'linies-table' in m.group(0):
            return m.group(0)
            
        return f'<div class="table-wrapper">\n{m.group(0)}\n</div>'
        
    new_content = re.sub(r'<table[^>]*>.*?</table>', repl, content, flags=re.DOTALL | re.IGNORECASE)
    
    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f'Updated {filepath}')
