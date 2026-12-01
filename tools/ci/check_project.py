"""Checks a Katalon Studio project before it is merged. Needs only Python 3, no Katalon license.

    python tools/ci/check_project.py .

It fails (exit 1) when:
  - an XML file of the project (.rs .tc .ts .dat .glbl .prj) is not well formed;
  - a script calls an object, test case or data file that doesn't exist WITH THAT EXACT LETTER CASE
    (Windows forgives 'common/CM_Login' for 'Common/CM_Login'; the Linux CI agent does not);
  - a suite lists a test case or data file that doesn't exist;
  - a callTestCase passes a variable the called test case doesn't declare;
  - a file holds an absolute Windows path (D:\\...), which breaks on every other machine
    (C:\\Training\\..., the course's agreed folder, is allowed);
  - a script uses a fixed delay (WebUI.delay, Mobile.delay) without a comment containing
    "allowed-delay:" on that line or the line above;
  - a file looks like it holds a secret (a GitHub token, a private key, an API key value).

On GitHub Actions each problem is also printed as an annotation on the file and line.
"""
import os
import re
import sys
import xml.dom.minidom as minidom

ROOT = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else '.')
SKIP_DIRS = {'.git', 'Reports', 'bin', 'Libs', '.cache', '.gradle', 'build', 'output', '.settings', 'Drivers', 'Plugins'}
XML_EXT = ('.rs', '.tc', '.ts', '.dat', '.glbl', '.prj')
TEXT_EXT = XML_EXT + ('.groovy', '.properties', '.csv', '.md', '.yml', '.yaml', '.json', '.txt', '.py', '.gradle')
ALLOWED_ABSOLUTE = ('c:\\training', 'c:\\\\training', 'c:/training')
ON_GITHUB = os.environ.get('GITHUB_ACTIONS') == 'true'

problems = []


def report(path, line, msg):
    rel = os.path.relpath(path, ROOT).replace(os.sep, '/')
    problems.append(f'{rel}:{line}: {msg}')
    if ON_GITHUB:
        print(f'::error file={rel},line={line}::{msg}')


def line_of(text, pos):
    return text.count('\n', 0, pos) + 1


def walk_files():
    for d, dirs, files in os.walk(ROOT):
        dirs[:] = [x for x in dirs if x not in SKIP_DIRS]
        for f in files:
            yield os.path.join(d, f)


def entities(folder, ext):
    """Paths under a Katalon folder, without the extension, in their real letter case."""
    base = os.path.join(ROOT, folder)
    out = set()
    for d, _, files in os.walk(base):
        for f in files:
            if f.endswith(ext):
                out.add(os.path.relpath(os.path.join(d, f), base).replace(os.sep, '/')[:-len(ext)])
    return out


def near(name, known):
    lower = {k.lower(): k for k in known}
    k = lower.get(name.lower())
    return f" (did you mean '{k}'? the letter case differs)" if k else ''


objects = entities('Object Repository', '.rs')
tests = entities('Test Cases', '.tc')
data_files = entities('Data Files', '.dat')

# test case variables
variables = {}
for t in tests:
    path = os.path.join(ROOT, 'Test Cases', t + '.tc')
    try:
        doc = minidom.parse(path)
        variables[t] = {v.getElementsByTagName('name')[0].firstChild.data for v in doc.getElementsByTagName('variable')
                        if v.getElementsByTagName('name') and v.getElementsByTagName('name')[0].firstChild}
    except Exception:
        variables[t] = set()

files = list(walk_files())
for path in files:
    if not path.endswith(TEXT_EXT):
        continue
    try:
        text = open(path, encoding='utf-8').read()
    except (UnicodeDecodeError, OSError):
        continue
    rel = os.path.relpath(path, ROOT).replace(os.sep, '/')
    is_tool = rel.startswith('tools/ci/')

    if path.endswith(XML_EXT):
        try:
            minidom.parseString(text.encode('utf-8'))
        except Exception as e:
            report(path, 1, f'not well-formed XML: {e}')

    if path.endswith('.groovy'):
        for m in re.finditer(r"findTestObject\('([^']+)'", text):
            name = m.group(1)
            name = name[len('Object Repository/'):] if name.startswith('Object Repository/') else name
            if not name.endswith('/') and name not in objects:
                report(path, line_of(text, m.start()), f"object '{name}' not found{near(name, objects)}")
        for m in re.finditer(r"findTestCase\('([^']+)'\)(?:\s*,\s*\[([^\]]*)\])?", text):
            name = m.group(1)
            name = name[len('Test Cases/'):] if name.startswith('Test Cases/') else name
            if name not in tests:
                report(path, line_of(text, m.start()), f"test case '{name}' not found{near(name, tests)}")
                continue
            for k in re.findall(r"\('(\w+)'\)\s*:", m.group(2) or ''):
                if k not in variables.get(name, set()):
                    report(path, line_of(text, m.start()), f"'{name}' has no variable '{k}'")
        for m in re.finditer(r"findTestData\('([^']+)'\)", text):
            name = m.group(1)
            name = name[len('Data Files/'):] if name.startswith('Data Files/') else name
            if name not in data_files:
                report(path, line_of(text, m.start()), f"data file '{name}' not found{near(name, data_files)}")
        lines = text.split('\n')
        for i, line in enumerate(lines):
            if re.search(r'\b(WebUI|Mobile|WS)\.delay\s*\(', line) and not line.lstrip().startswith('//'):
                if 'allowed-delay:' not in line and (i == 0 or 'allowed-delay:' not in lines[i - 1]):
                    report(path, i + 1, 'fixed delay: wait for an element or a result instead '
                                        '(or explain why with a comment "// allowed-delay: <reason>")')

    if path.endswith('.ts'):
        for m in re.finditer(r'<testCaseId>Test Cases/([^<]+)</testCaseId>', text):
            if m.group(1) not in tests:
                report(path, line_of(text, m.start()), f"suite lists '{m.group(1)}', which doesn't exist{near(m.group(1), tests)}")
        for m in re.finditer(r'<testDataId>Data Files/([^<]+)</testDataId>', text):
            if m.group(1) not in data_files:
                report(path, line_of(text, m.start()), f"suite binds data file '{m.group(1)}', which doesn't exist{near(m.group(1), data_files)}")

    if path.endswith('.dat'):
        m = re.search(r'<dataSourceUrl>([^<]*)</dataSourceUrl>', text)
        internal = '<isInternalPath>true</isInternalPath>' in text
        if m and m.group(1) and internal and not os.path.exists(os.path.join(ROOT, m.group(1))):
            report(path, line_of(text, m.start()), f"data source '{m.group(1)}' not found in the project")

    if not is_tool and path.endswith(XML_EXT + ('.groovy', '.properties', '.csv')):
        for m in re.finditer(r"(?<![A-Za-z0-9])[A-Za-z]:(?:\\\\|\\|/)[^'\"<>\s]*", text):
            if not m.group(0).lower().startswith(ALLOWED_ABSOLUTE):
                report(path, line_of(text, m.start()), f"absolute path '{m.group(0)}': use a path relative to the project, or a profile variable")

    if not is_tool:
        for pat, what in [(r'ghp_[A-Za-z0-9]{30,}', 'a GitHub token'), (r'github_pat_[A-Za-z0-9_]{30,}', 'a GitHub token'),
                          (r'-----BEGIN [A-Z ]*PRIVATE KEY-----', 'a private key'), (r'AKIA[0-9A-Z]{16}', 'an AWS key'),
                          (r'(?i)api[_-]?key\s*[=:]\s*[\'"]?(?!\$)[A-Za-z0-9._-]{20,}', 'an API key value')]:
            for m in re.finditer(pat, text):
                report(path, line_of(text, m.start()), f'looks like {what}: keep secrets in the CI secret store, never in the repository')

print(f'Checked {len(objects)} objects, {len(tests)} test cases, {len(data_files)} data files, {len(files)} files.')
if problems:
    print(f'{len(problems)} problem(s):')
    for p in problems:
        print('  ' + p)
    sys.exit(1)
print('No problems found.')
