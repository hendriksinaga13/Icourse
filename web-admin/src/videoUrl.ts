const YOUTUBE_ID_REGEX = /^[a-zA-Z0-9_-]{11}$/;

export function extractYouTubeVideoId(rawUrl: string): string | null {
  const trimmed = rawUrl.trim();
  if (!trimmed.startsWith('https://') && !trimmed.startsWith('http://')) {
    return null;
  }

  try {
    const parsed = new URL(trimmed);
    const host = parsed.hostname.toLowerCase();
    let candidate: string | null = null;

    if (host === 'youtu.be' || host === 'www.youtu.be') {
      candidate = parsed.pathname.replace(/^\//, '').split('/')[0] ?? null;
    } else if (
      host === 'youtube.com' ||
      host === 'www.youtube.com' ||
      host === 'm.youtube.com' ||
      host === 'music.youtube.com' ||
      host === 'youtube-nocookie.com' ||
      host === 'www.youtube-nocookie.com'
    ) {
      if (parsed.pathname === '/watch') {
        candidate = parsed.searchParams.get('v');
      } else if (parsed.pathname.startsWith('/embed/')) {
        candidate = parsed.pathname.slice('/embed/'.length).split('/')[0] ?? null;
      } else if (parsed.pathname.startsWith('/shorts/')) {
        candidate = parsed.pathname.slice('/shorts/'.length).split('/')[0] ?? null;
      } else if (parsed.pathname.startsWith('/live/')) {
        candidate = parsed.pathname.slice('/live/'.length).split('/')[0] ?? null;
      }
    }

    return candidate && YOUTUBE_ID_REGEX.test(candidate.trim()) ? candidate.trim() : null;
  } catch {
    return null;
  }
}

export function detectVideoSourceLabel(rawUrl: string): 'YouTube' | 'Bunny HLS' | 'MP4' | 'Video HTTPS' {
  if (extractYouTubeVideoId(rawUrl)) return 'YouTube';
  const lower = rawUrl.toLowerCase();
  if (lower.includes('.m3u8')) return 'Bunny HLS';
  if (lower.includes('.mp4')) return 'MP4';
  return 'Video HTTPS';
}
