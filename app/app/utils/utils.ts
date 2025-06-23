export default function getIdFromUrl(url: string): number | null {
    if (!url) return null;
  
    const parts = url.split('/');
    return Number(parts[parts.length - 1]) || null;
  }
  