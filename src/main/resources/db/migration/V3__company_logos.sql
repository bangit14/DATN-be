-- Seed companies have no logo: use each company's website icon (Google's public favicon service, 128px).
-- Only fills empty logos, so logos uploaded by employers are kept. Companies without a website keep the initial-letter fallback.
-- ponytail: hot-linked icons; upload real logos to S3 if the app must not depend on google.com for images.
UPDATE companies
SET logo_url = 'https://www.google.com/s2/favicons?sz=128&domain='
               || regexp_replace(website_url, '^https?://(www\.)?([^/:?#]+).*$', '\2'),
    updated_at = NOW()
WHERE COALESCE(logo_url, '') = ''
  AND website_url ~ '^https?://[^/]';
