import type { DomainEvaluation, TrackerCategoryId } from './types';

export interface DomainRuleEntry {
  category: TrackerCategoryId;
  sourceName: string;
}

interface EngineSnapshot {
  allowlist: Set<string>;
  customBlocklist: Set<string>;
  blockedDomains: Map<string, DomainRuleEntry>;
}

const IGNORED_HOSTS = new Set([
  'localhost',
  'localhost.localdomain',
  'local',
  'broadcasthost',
  'ip6-localhost',
  'ip6-loopback',
  'ip6-localnet',
  'ip6-mcastprefix',
  'ip6-allnodes',
  'ip6-allrouters',
  'ip6-allhosts',
  '0.0.0.0',
]);

export function normalizeDomain(input: string): string | null {
  let cleaned = input.trim().toLowerCase();
  while (cleaned.endsWith('.')) {
    cleaned = cleaned.slice(0, -1);
  }
  if (!cleaned || cleaned.length > 253) return null;
  if (IGNORED_HOSTS.has(cleaned)) return null;
  if (!cleaned.includes('.')) return null;
  if (/[\s/:]/.test(cleaned)) return null;
  return cleaned;
}

/**
 * Parses standard hosts lines (`0.0.0.0 example.com`, `127.0.0.1 example.com`),
 * AdGuard/ABP rules (`||example.com^`), and raw domain lines.
 */
export function parseHostsLines(rawText: string): string[] {
  const result: string[] = [];
  const lines = rawText.split(/\r?\n/);

  for (const rawLine of lines) {
    const commentIdx = rawLine.indexOf('#');
    const noComment = commentIdx >= 0 ? rawLine.slice(0, commentIdx) : rawLine;
    const trimmed = noComment.trim();
    if (!trimmed || trimmed.startsWith('!') || trimmed.startsWith('[')) {
      continue;
    }

    let extracted: string | null = null;
    if (trimmed.startsWith('||')) {
      const rest = trimmed.slice(2);
      const endMatch = rest.search(/[\^$/]/);
      extracted = endMatch > 0 ? rest.slice(0, endMatch) : endMatch === -1 ? rest : null;
    } else if (trimmed.startsWith('@@')) {
      continue;
    } else {
      const parts = trimmed.split(/\s+/);
      if (
        parts.length >= 2 &&
        (parts[0] === '0.0.0.0' || parts[0] === '127.0.0.1' || parts[0] === '::' || parts[0] === '::1')
      ) {
        extracted = parts[1];
      } else if (parts.length === 1) {
        extracted = parts[0];
      }
    }

    if (extracted) {
      const normalized = normalizeDomain(extracted);
      if (normalized) {
        result.push(normalized);
      }
    }
  }

  return result;
}

export function categorizeDomain(domain: string, sourceCategoryTag: string): TrackerCategoryId {
  if (
    domain.includes('facebook') ||
    domain.includes('fbcdn') ||
    domain.includes('instagram') ||
    domain.includes('tiktok') ||
    domain.includes('snapchat') ||
    domain.includes('twitter') ||
    domain.includes('ads-twitter') ||
    domain.includes('linkedin') ||
    domain.includes('licdn') ||
    domain.includes('pinterest') ||
    domain.includes('reddit')
  ) {
    return 'SOCIAL_TRACKER';
  }

  if (
    domain.includes('samsung') ||
    domain.includes('miui') ||
    domain.includes('xiaomi') ||
    domain.includes('hicloud') ||
    domain.includes('oneplus') ||
    domain.includes('oppomobile') ||
    domain.includes('diagmon') ||
    domain.includes('nvidia') ||
    domain.includes('device-metrics')
  ) {
    return 'OEM_TELEMETRY';
  }

  if (
    domain.includes('coinhive') ||
    domain.includes('coin-hive') ||
    domain.includes('authedmine') ||
    domain.includes('crypto-loot') ||
    domain.includes('webmine') ||
    domain.includes('popads') ||
    domain.includes('popcash') ||
    domain.includes('exoclick') ||
    domain.includes('trafficjunky') ||
    sourceCategoryTag.toLowerCase().includes('malware')
  ) {
    if (domain.includes('ad') && !domain.includes('popad')) {
      return 'ADVERTISING';
    }
    return 'MALWARE_PHISHING';
  }

  if (
    domain.includes('analytics') ||
    domain.includes('telemetry') ||
    domain.includes('metrics') ||
    domain.includes('adjust.') ||
    domain.includes('appsflyer') ||
    domain.includes('branch.io') ||
    domain.includes('app.link') ||
    domain.includes('flurry') ||
    domain.includes('mixpanel') ||
    domain.includes('amplitude') ||
    domain.includes('segment.') ||
    domain.includes('sentry') ||
    domain.includes('datadog') ||
    domain.includes('bugsnag') ||
    domain.includes('hotjar') ||
    domain.includes('fullstory') ||
    domain.includes('scorecardresearch') ||
    domain.includes('moatads') ||
    domain.includes('quantserve') ||
    domain.includes('omtrdc') ||
    domain.includes('demdex') ||
    domain.includes('bluekai') ||
    domain.includes('krxd') ||
    domain.includes('liveramp') ||
    domain.includes('clarity.ms') ||
    domain.includes('app-measurement') ||
    domain.includes('tagmanager') ||
    domain.includes('kochava') ||
    domain.includes('braze') ||
    domain.includes('clevertap') ||
    sourceCategoryTag.toLowerCase().includes('tracker')
  ) {
    return 'ANALYTICS_TRACKER';
  }

  return 'ADVERTISING';
}

export class FilterEngine {
  private snapshot: EngineSnapshot = {
    allowlist: new Set(),
    customBlocklist: new Set(),
    blockedDomains: new Map(),
  };

  get activeRuleCount(): number {
    return this.snapshot.blockedDomains.size + this.snapshot.customBlocklist.size;
  }

  updateSnapshot(
    allowlist: Set<string>,
    customBlocklist: Set<string>,
    blockedDomains: Map<string, DomainRuleEntry>,
  ): void {
    this.snapshot = {
      allowlist,
      customBlocklist,
      blockedDomains,
    };
  }

  evaluateDomain(rawDomain: string): DomainEvaluation {
    const domain = normalizeDomain(rawDomain);
    if (!domain) {
      return {
        domain: rawDomain,
        isBlocked: false,
        category: 'ALLOWED',
        matchedRule: null,
        sourceName: 'Invalid Host',
      };
    }

    const current = this.snapshot;

    // 1. User allowlist always takes precedence (including parent domain matches)
    const allowedMatch = this.findMatchingDomain(domain, current.allowlist);
    if (allowedMatch) {
      return {
        domain,
        isBlocked: false,
        category: 'ALLOWED',
        matchedRule: allowedMatch,
        sourceName: 'User Allowlist',
      };
    }

    // 2. User custom blocklist
    const customMatch = this.findMatchingDomain(domain, current.customBlocklist);
    if (customMatch) {
      return {
        domain,
        isBlocked: true,
        category: 'CUSTOM_BLOCK',
        matchedRule: customMatch,
        sourceName: 'Custom Blocklist',
      };
    }

    // 3. AdAway & community filter sources
    let candidate: string | null = domain;
    while (candidate !== null) {
      const entry = current.blockedDomains.get(candidate);
      if (entry) {
        return {
          domain,
          isBlocked: true,
          category: entry.category,
          matchedRule: candidate,
          sourceName: entry.sourceName,
        };
      }
      const dot = candidate.indexOf('.');
      candidate = dot > 0 && dot < candidate.length - 1 ? candidate.slice(dot + 1) : null;
    }

    return {
      domain,
      isBlocked: false,
      category: 'ALLOWED',
      matchedRule: null,
      sourceName: 'Clean DNS',
    };
  }

  private findMatchingDomain(domain: string, set: Set<string>): string | null {
    if (set.size === 0) return null;
    let candidate: string | null = domain;
    while (candidate !== null) {
      if (set.has(candidate)) return candidate;
      const dot = candidate.indexOf('.');
      candidate = dot > 0 && dot < candidate.length - 1 ? candidate.slice(dot + 1) : null;
    }
    return null;
  }
}
