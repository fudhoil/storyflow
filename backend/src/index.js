import cors from 'cors';
import express from 'express';
import WattpadScraper from 'wattpad-scraper';
import {
  chapterIdFromUrl,
  fetchStoryById,
  fetchUserByUsername,
  fetchUserStories,
  mapAuthorDetail,
  mapAuthorSummaryFromSearch,
  mapStoryResponse,
  searchUsers,
  storyIdFromUrl,
} from './wattpadApi.js';

const app = express();
const scraper = new WattpadScraper();
const PORT = process.env.PORT || 3847;

app.use(cors());
app.use(express.json());

app.get('/health', (_req, res) => {
  res.json({ status: 'ok', service: 'storyflow-api' });
});

const SEARCH_CACHE_TTL_MS = 5 * 60 * 1000;
const SEARCH_CACHE_MAX_ENTRIES = 100;
const searchCache = new Map();

function getCachedSearch(key) {
  const entry = searchCache.get(key);
  if (!entry) return null;
  if (Date.now() - entry.timestamp > SEARCH_CACHE_TTL_MS) {
    searchCache.delete(key);
    return null;
  }
  return entry.payload;
}

function setCachedSearch(key, payload) {
  if (searchCache.size >= SEARCH_CACHE_MAX_ENTRIES) {
    searchCache.delete(searchCache.keys().next().value);
  }
  searchCache.set(key, { timestamp: Date.now(), payload });
}

app.get('/api/search', async (req, res) => {
  const query = String(req.query.q || '').trim();
  if (!query) {
    return res.status(400).json({ error: 'Missing search query. Use ?q=your+search' });
  }

  const cacheKey = query.toLowerCase();
  const cached = getCachedSearch(cacheKey);
  if (cached) {
    return res.json(cached);
  }

  try {
    const results = await scraper.search(query);
    const stories = results.map((story) => ({
      id: storyIdFromUrl(story.link),
      title: story.title,
      author: story.author,
      url: story.link,
      coverUrl: story.thumbnail,
      reads: story.reads,
      votes: story.votes,
      partCount: story.parts,
      description: story.description,
    }));
    const payload = { query, count: stories.length, stories };
    setCachedSearch(cacheKey, payload);
    res.json(payload);
  } catch (error) {
    res.status(502).json({ error: 'Search failed', message: error.message });
  }
});

app.get('/api/search/users', async (req, res) => {
  const query = String(req.query.q || '').trim();
  if (!query) {
    return res.status(400).json({ error: 'Missing search query. Use ?q=username' });
  }

  try {
    const results = await searchUsers(query);
    const users = (Array.isArray(results) ? results : []).map(mapAuthorSummaryFromSearch);
    res.json({ query, count: users.length, users });
  } catch (error) {
    const status = error.status === 404 ? 404 : 502;
    res.status(status).json({ error: 'User search failed', message: error.message });
  }
});

app.get('/api/author', async (req, res) => {
  const username = String(req.query.username || '').trim();
  if (!username) {
    return res.status(400).json({ error: 'Missing username. Use ?username=...' });
  }

  try {
    const [user, storyPayload] = await Promise.all([
      fetchUserByUsername(username),
      fetchUserStories(username),
    ]);
    const stories = storyPayload.stories || [];
    res.json(mapAuthorDetail(user, stories));
  } catch (error) {
    const status = error.status === 404 ? 404 : 502;
    res.status(status).json({ error: 'Failed to load author', message: error.message });
  }
});

app.get('/api/story', async (req, res) => {
  const url = String(req.query.url || '').trim();
  if (!url) {
    return res.status(400).json({ error: 'Missing story URL. Use ?url=https://...' });
  }

  const storyId = storyIdFromUrl(url);
  if (!storyId) {
    return res.status(400).json({ error: 'Could not parse story ID from URL' });
  }

  try {
    const story = await fetchStoryById(storyId);
    res.json(mapStoryResponse(story, url));
  } catch (error) {
    res.status(502).json({ error: 'Failed to load story', message: error.message });
  }
});

app.get('/api/chapter', async (req, res) => {
  const url = String(req.query.url || '').trim();
  if (!url) {
    return res.status(400).json({ error: 'Missing chapter URL. Use ?url=https://...' });
  }

  try {
    const pages = await scraper.read(url);
    const content = pages.map((page) => page.content).join('\n\n');
    if (!content.trim()) {
      return res.status(502).json({
        error: 'Failed to load chapter',
        message: 'Chapter content came back empty. Please try again.',
      });
    }
    const wordCount = content.split(/\s+/).filter(Boolean).length;
    const readingMinutes = Math.max(1, Math.ceil(wordCount / 220));

    res.json({
      id: chapterIdFromUrl(url),
      url,
      pageCount: pages.length,
      content,
      wordCount,
      readingMinutes,
    });
  } catch (error) {
    res.status(502).json({ error: 'Failed to load chapter', message: error.message });
  }
});

app.listen(PORT, '0.0.0.0', () => {
  console.log(`Storyflow API listening on http://0.0.0.0:${PORT}`);
});
