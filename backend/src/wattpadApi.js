const USER_AGENT =
  'Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36';

export function storyIdFromUrl(url) {
  const match = String(url).match(/\/story\/(\d+)/) || String(url).match(/wattpad\.com\/(\d+)/);
  return match ? match[1] : null;
}

export function chapterIdFromUrl(url) {
  const match = String(url).match(/wattpad\.com\/(\d+)/);
  return match ? match[1] : null;
}

function formatCompactNumber(value) {
  const n = Number(value);
  if (!Number.isFinite(n)) return null;
  if (n >= 1_000_000) return `${(n / 1_000_000).toFixed(1).replace(/\.0$/, '')}M`;
  if (n >= 1_000) return `${(n / 1_000).toFixed(1).replace(/\.0$/, '')}K`;
  return String(n);
}

async function wattpadGet(path) {
  const response = await fetch(`https://www.wattpad.com${path}`, {
    headers: {
      'User-Agent': USER_AGENT,
      Accept: 'application/json',
    },
  });

  if (!response.ok) {
    const error = new Error(`Wattpad API error ${response.status} for ${path}`);
    error.status = response.status;
    throw error;
  }

  return response.json();
}

export async function fetchStoryById(storyId) {
  return wattpadGet(
    `/api/v3/stories/${storyId}?fields=id,title,description,cover,readCount,voteCount,completed,user(name),parts(id,title,url,length,voteCount,readCount)`
  );
}

export async function fetchUserByUsername(username) {
  return wattpadGet(`/api/v3/users/${encodeURIComponent(username)}`);
}

export async function fetchUserStories(username) {
  return wattpadGet(`/api/v3/users/${encodeURIComponent(username)}/stories`);
}

export async function searchUsers(query) {
  const response = await fetch(
    `https://www.wattpad.com/v4/search/users?query=${encodeURIComponent(query)}`,
    {
      headers: {
        'User-Agent': USER_AGENT,
        Accept: 'application/json',
      },
    }
  );

  if (!response.ok) {
    const error = new Error(`Wattpad user search error ${response.status}`);
    error.status = response.status;
    throw error;
  }

  return response.json();
}

export function mapStorySummaryFromApi(story, fallbackAuthor = '') {
  const author = story.user?.name || fallbackAuthor || '';
  return {
    id: story.id != null ? String(story.id) : null,
    title: story.title || '',
    author,
    url: story.url || `https://www.wattpad.com/story/${story.id}`,
    coverUrl: story.cover || null,
    reads: story.readCount != null ? formatCompactNumber(story.readCount) : null,
    votes: story.voteCount != null ? formatCompactNumber(story.voteCount) : null,
    partCount: story.numParts != null ? String(story.numParts) : null,
    description: story.description || null,
  };
}

export function mapAuthorSummaryFromSearch(user) {
  return {
    username: user.username || '',
    name: user.name || null,
    avatar: user.avatar || null,
    description: user.description || null,
    numFollowers: user.numFollowers ?? null,
    numStories: user.numStoriesPublished ?? null,
  };
}

export function mapAuthorDetail(user, stories) {
  return {
    username: user.username || '',
    name: user.name || user.user?.fullname || null,
    avatar: user.avatar || null,
    description: user.description || null,
    numFollowers: user.numFollowers ?? null,
    numFollowing: user.numFollowing ?? null,
    numStories: user.numStoriesPublished ?? stories.length,
    stories: stories.map((story) => mapStorySummaryFromApi(story, user.username || '')),
  };
}

export function mapStoryResponse(story, sourceUrl) {
  const chapters = (story.parts || []).map((part, index) => ({
    index,
    id: String(part.id),
    title: part.title,
    url: part.url,
    wordCount: part.length,
    reads: part.readCount,
    votes: part.voteCount,
  }));

  return {
    id: String(story.id),
    url: sourceUrl || `https://www.wattpad.com/story/${story.id}`,
    title: story.title,
    author: story.user?.name || '',
    coverUrl: story.cover,
    description: story.description,
    reads: story.readCount,
    votes: story.voteCount,
    completed: story.completed,
    chapterCount: chapters.length,
    chapters,
  };
}
