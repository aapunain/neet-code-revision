#!/usr/bin/env node
// Looks up NeetCode problem metadata (title, topic, difficulty, list position) from neetcode.io.
//
// Usage:
//   node scripts/neetcode-catalog.mjs <neetcode-slug> [...]   # metadata for specific problems
//   node scripts/neetcode-catalog.mjs --nc250                 # the full NeetCode 250, in order
//
// "slug" is the NeetCode slug from https://neetcode.io/problems/<slug> (it often differs from LeetCode's).
// "index" is the position in NeetCode's full problem list; QuestionCatalog orders questions by
// topic, then by this index. NeetCode has no public API, so this parses its site bundle and may
// need updating if the site changes.

const SITE = 'https://neetcode.io';

async function loadProblems() {
  const html = await (await fetch(SITE + '/')).text();
  const bundle = html.match(/src="(main\.[0-9a-f]+\.js)"/)?.[1];
  if (!bundle) throw new Error('Could not find main bundle on ' + SITE);
  const js = await (await fetch(`${SITE}/${bundle}`)).text();
  const start = js.indexOf('[{problem:"');
  if (start < 0) throw new Error('Problem list not found in bundle ' + bundle);
  let depth = 0, end = start, quote = null;
  for (; end < js.length; end++) {
    const c = js[end];
    if (quote) {
      if (c === '\\') end++;
      else if (c === quote) quote = null;
      continue;
    }
    if (c === '"' || c === "'" || c === '`') quote = c;
    else if (c === '[') depth++;
    else if (c === ']' && --depth === 0) break;
  }
  // The array is a plain object literal (strings, numbers, !0/!1 booleans).
  const problems = new Function('return ' + js.slice(start, end + 1))();
  return problems.map((p, index) => ({
    slug: (p.ncLink || p.link).replace(/\/$/, ''),
    title: p.problem,
    topic: p.pattern,
    difficulty: p.difficulty,
    neetcode250: !!p.neetcode250,
    neetcode150: !!p.neetcode150,
    index,
  }));
}

const args = process.argv.slice(2);
if (args.length === 0) {
  console.error('Usage: node scripts/neetcode-catalog.mjs <slug> [...] | --nc250');
  process.exit(2);
}
const problems = await loadProblems();
if (args[0] === '--nc250') {
  console.log(JSON.stringify(problems.filter((p) => p.neetcode250), null, 2));
} else {
  const bySlug = new Map(problems.map((p) => [p.slug, p]));
  const result = args.map((slug) => bySlug.get(slug) ?? { slug, error: 'not in NeetCode problem list (may be a course problem)' });
  console.log(JSON.stringify(result, null, 2));
}
