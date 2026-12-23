# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: dc01.spec.ts >> R-CH-03 | Candidature refusée après la date limite
- Location: tests\dc01.spec.ts:48:5

# Error details

```
Error: CONFIGURATION : jar introuvable : C:\Users\tankpad\Desktop\StageFlow-Tests\versions-US09\A-HA-changement-HA\target\stageflow-lite-1.0.0.jar
```

# Test source

```ts
  1  | import { spawn } from 'node:child_process';
  2  | import fs from 'node:fs';
  3  | import net from 'node:net';
  4  | import path from 'node:path';
  5  | import { BASE_URL, CHEMIN_JAR, version } from './config';
  6  | 
  7  | const pause = (ms: number) => new Promise(r => setTimeout(r, ms));
  8  | 
  9  | function portOccupe(port: number): Promise<boolean> {
  10 |   return new Promise(resolve => {
  11 |     const s = net.connect({ port, host: 'localhost' });
  12 |     s.once('connect', () => { s.destroy(); resolve(true); });
  13 |     s.once('error', () => resolve(false));
  14 |   });
  15 | }
  16 | 
  17 | /** Démarre une instance neuve (base H2 vide + données de démonstration). */
  18 | export async function demarrerServeur(fichierLog: string, urlBase?: string) {
> 19 |   if (!fs.existsSync(CHEMIN_JAR)) throw new Error(`CONFIGURATION : jar introuvable : ${CHEMIN_JAR}`);
     |                                         ^ Error: CONFIGURATION : jar introuvable : C:\Users\tankpad\Desktop\StageFlow-Tests\versions-US09\A-HA-changement-HA\target\stageflow-lite-1.0.0.jar
  20 |   // Sans ce contrôle, on pourrait tester par erreur une autre instance déjà lancée.
  21 |   if (await portOccupe(version.port)) throw new Error(`CONFIGURATION : le port ${version.port} est déjà utilisé.`);
  22 | 
  23 |   const java = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME, 'bin', 'java') : 'java';
  24 |   fs.mkdirSync(path.dirname(fichierLog), { recursive: true });
  25 |   const log = fs.openSync(fichierLog, 'w');
  26 |   // Scénarios DC-01 : l'URL de la base est remplacée (jamais ajoutée en double) et le fuseau est fixé.
  27 |   const args = urlBase
  28 |     ? [...version.argumentsJava.filter(a => !a.startsWith('--spring.datasource.url=')), `--spring.datasource.url=${urlBase}`]
  29 |     : version.argumentsJava;
  30 |   const proc = spawn(java, ['-Duser.timezone=Africa/Casablanca', '-Dh2.bindAddress=localhost', '-jar', CHEMIN_JAR,
  31 |     `--server.port=${version.port}`, ...args],
  32 |     { stdio: ['ignore', log, log] });
  33 |   let erreur: Error | undefined;
  34 |   proc.on('error', e => { erreur = e; });
  35 | 
  36 |   const arreter = async () => {
  37 |     if (proc.exitCode === null && !erreur) {
  38 |       const fin = new Promise(r => proc.once('exit', r));
  39 |       proc.kill();
  40 |       await fin;
  41 |     }
  42 |     fs.closeSync(log);
  43 |   };
  44 | 
  45 |   const limite = Date.now() + 90_000;
  46 |   while (Date.now() < limite) {
  47 |     if (erreur || proc.exitCode !== null) break;
  48 |     try {
  49 |       if ((await fetch(`${BASE_URL}/login`)).ok) return { arreter };
  50 |     } catch { /* pas encore prêt */ }
  51 |     await pause(500);
  52 |   }
  53 |   await arreter();
  54 |   throw new Error(`CONFIGURATION : l'application n'a pas démarré (${erreur?.message ?? 'voir ' + fichierLog}).`);
  55 | }
  56 | 
```