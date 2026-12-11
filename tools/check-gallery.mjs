import fs from 'node:fs/promises';
import crypto from 'node:crypto';
const catalog = JSON.parse(await fs.readFile(new URL('../stickers/andy/catalog.json',import.meta.url),'utf8'));
const html = await fs.readFile(new URL('../index.html',import.meta.url),'utf8');
if(catalog.length!==68 || new Set(catalog.map(x=>x.nr)).size!==68) throw new Error('Expected 68 unique motifs');
if((html.match(/data-sticker="/g)||[]).length!==68) throw new Error('Expected 68 static gallery cards');
for(const [i,item] of catalog.entries()) {
  if(item.nr!==i+1 || !html.includes(`href="${item.file}"`)) throw new Error('Missing gallery link '+item.nr);
  const buf=await fs.readFile(new URL('../'+item.file,import.meta.url));
  const sha=crypto.createHash('sha1').update(Buffer.from('blob '+buf.length+'\0')).update(buf).digest('hex');
  if(sha!==item.sha || buf.length!==item.bytes || buf.toString('hex',0,8)!=='89504e470d0a1a0a' || buf.readUInt32BE(16)!==512 || buf.readUInt32BE(20)!==512) throw new Error('Invalid original '+item.nr);
  if(!buf.includes(Buffer.from('acTL'))) throw new Error('Expected animated PNG '+item.nr);
}
JSON.parse(await fs.readFile(new URL('../help-topics.json',import.meta.url),'utf8'));
console.log('68 original APNGs, hashes, dimensions, static cards, download links and help data: OK');
