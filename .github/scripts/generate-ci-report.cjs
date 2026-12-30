const fs = require('node:fs');
const path = require('node:path');

const REPORT_MARKER = '<!-- lista-precos-ci-report -->';
const DEFAULT_SONAR_HOST = 'https://sonarcloud.io';
const DEFAULT_PROJECT_KEY = 'Guilherme-Kaua_lista-precos';

function readJsonIfExists(filePath) {
  if (!fs.existsSync(filePath)) return null;
  try {
    return JSON.parse(fs.readFileSync(filePath, 'utf8'));
  } catch (err) {
    console.warn(`Não foi possível ler JSON em ${filePath}: ${err.message}`);
    return null;
  }
}

function unescapeXml(value) {
  return String(value || '')
    .replaceAll('&quot;', '"')
    .replaceAll('&apos;', "'")
    .replaceAll('&lt;', '<')
    .replaceAll('&gt;', '>')
    .replaceAll('&amp;', '&');
}

function parseJunitXml(xmlPath) {
  const empty = {
    found: false,
    total: 0,
    passed: 0,
    failed: 0,
    skipped: 0,
    durationMs: null,
    failedTests: [],
  };

  if (!fs.existsSync(xmlPath)) return empty;

  const content = fs.readFileSync(xmlPath, 'utf8');
  const readCommentNumber = (label) => {
    const match = content.match(new RegExp(`<!--\\s*${label}\\s+([\\d.]+)\\s*-->`));
    return match ? Number(match[1]) : null;
  };

  const failedTests = [];
  const testcaseBlockRegex = /<testcase\b([^>]*)>([\s\S]*?)<\/testcase>/g;
  let match;
  while ((match = testcaseBlockRegex.exec(content)) !== null) {
    const attrs = match[1];
    const body = match[2];
    const failMatch = body.match(/<(failure|error)\b([^>]*)>([\s\S]*?)<\/\1>/);
    if (!failMatch) continue;

    const nameMatch = attrs.match(/\bname="([^"]+)"/);
    const msgMatch = failMatch[2].match(/\bmessage="([^"]*)"/);
    const rawStack = unescapeXml(failMatch[3]).trim();
    const firstLines = rawStack.split(/\r?\n/).slice(0, 6).join('\n');

    failedTests.push({
      name: unescapeXml(nameMatch ? nameMatch[1] : 'Teste sem nome'),
      message: unescapeXml(msgMatch ? msgMatch[1] : 'Falha na asserção'),
      details: firstLines,
    });
  }

  let total = readCommentNumber('tests');
  let passed = readCommentNumber('pass');
  let failed = readCommentNumber('fail');
  let skipped = (readCommentNumber('skipped') || 0) + (readCommentNumber('todo') || 0);
  const durationMs = readCommentNumber('duration_ms');

  if (total === null) {
    const allTestcases = content.match(/<testcase\b/g) || [];
    total = allTestcases.length;
    failed = failedTests.length;
    passed = Math.max(0, total - failed - skipped);
  } else {
    failed = failed ?? failedTests.length;
    passed = passed ?? Math.max(0, total - failed - skipped);
  }

  return {
    found: true,
    total,
    passed,
    failed,
    skipped,
    durationMs,
    failedTests,
  };
}

function parseSurefireDir(dirPath) {
  const empty = {
    found: false,
    total: 0,
    passed: 0,
    failed: 0,
    errors: 0,
    skipped: 0,
    failedTests: [],
  };

  if (!fs.existsSync(dirPath)) return empty;
  const files = fs
    .readdirSync(dirPath)
    .filter((name) => name.startsWith('TEST-') && name.endsWith('.xml'))
    .map((name) => path.join(dirPath, name));

  if (files.length === 0) return empty;

  let total = 0;
  let failed = 0;
  let errors = 0;
  let skipped = 0;
  const failedTests = [];

  for (const filePath of files) {
    const content = fs.readFileSync(filePath, 'utf8');
    const attrNumber = (attr) => {
      const m = content.match(new RegExp(`<testsuite[^>]*\\b${attr}="(\\d+)"`));
      return m ? Number(m[1]) : 0;
    };

    total += attrNumber('tests');
    failed += attrNumber('failures');
    errors += attrNumber('errors');
    skipped += attrNumber('skipped');

    const testcaseRegex = /<testcase\b([^>]*)>([\s\S]*?)<\/testcase>/g;
    let tc;
    while ((tc = testcaseRegex.exec(content)) !== null) {
      const failMatch = tc[2].match(/<(failure|error)\b([^>]*)>([\s\S]*?)<\/\1>/);
      if (!failMatch) continue;
      const nameMatch = tc[1].match(/\bname="([^"]+)"/);
      const classMatch = tc[1].match(/\bclassname="([^"]+)"/);
      const msgMatch = failMatch[2].match(/\bmessage="([^"]*)"/);
      const shortClass = classMatch ? classMatch[1].split('.').pop() : path.basename(filePath);
      failedTests.push({
        name: `[Backend] ${shortClass} > ${unescapeXml(nameMatch ? nameMatch[1] : 'Teste')}`,
        message: unescapeXml(msgMatch ? msgMatch[1] : 'Falha no teste'),
        details: unescapeXml(failMatch[3]).trim().split(/\r?\n/).slice(0, 6).join('\n'),
      });
    }
  }

  const totalFailed = failed + errors;
  return {
    found: true,
    total,
    passed: Math.max(0, total - totalFailed - skipped),
    failed: totalFailed,
    errors,
    skipped,
    failedTests,
  };
}

function parseJacocoCsv(csvPath) {
  if (!fs.existsSync(csvPath)) return null;
  const lines = fs.readFileSync(csvPath, 'utf8').trim().split(/\r?\n/);
  if (lines.length <= 1) return null;

  let branchMissed = 0;
  let branchCovered = 0;
  let lineMissed = 0;
  let lineCovered = 0;

  for (let i = 1; i < lines.length; i += 1) {
    const parts = lines[i].split(',');
    if (parts.length < 9) continue;
    branchMissed += Number(parts[5] || 0);
    branchCovered += Number(parts[6] || 0);
    lineMissed += Number(parts[7] || 0);
    lineCovered += Number(parts[8] || 0);
  }

  const totalLines = lineCovered + lineMissed;
  const totalBranches = branchCovered + branchMissed;
  return {
    linePct: totalLines > 0 ? ((lineCovered / totalLines) * 100).toFixed(1) : '0.0',
    branchPct: totalBranches > 0 ? ((branchCovered / totalBranches) * 100).toFixed(1) : '0.0',
    linesCovered: lineCovered,
    totalLines,
  };
}

function buildAuthHeaders(sonarToken) {
  if (!sonarToken) return {};
  return {
    Authorization: `Basic ${Buffer.from(`${sonarToken}:`).toString('base64')}`,
  };
}

async function sonarGet(baseUrl, endpoint, sonarToken) {
  const url = `${baseUrl.replace(/\/+$/, '')}${endpoint}`;
  const res = await fetch(url, { headers: buildAuthHeaders(sonarToken) });
  if (!res.ok) {
    console.warn(`SonarQube Cloud respondeu HTTP ${res.status} em ${endpoint}`);
    return null;
  }
  return res.json();
}

async function waitForPrAnalysis(baseUrl, projectKey, prNumber, expectedSha, sonarToken) {
  if (!prNumber) return;
  const maxAttempts = 10;
  for (let attempt = 1; attempt <= maxAttempts; attempt += 1) {
    const data = await sonarGet(
      baseUrl,
      `/api/project_pull_requests/list?project=${encodeURIComponent(projectKey)}`,
      sonarToken
    );
    const prEntry = (data?.pullRequests || []).find((pr) => String(pr.key) === String(prNumber));
    const shaMatches = !expectedSha || (prEntry?.commit?.sha || '').startsWith(expectedSha.slice(0, 7));

    if (prEntry && shaMatches) {
      console.log(`Análise do PR #${prNumber} encontrada no SonarQube Cloud (tentativa ${attempt}).`);
      return;
    }

    if (attempt < maxAttempts) {
      await new Promise((resolve) => setTimeout(resolve, 3000));
    }
  }
  console.warn(`Prosseguindo com os dados disponíveis do SonarQube Cloud para o PR #${prNumber}.`);
}

function extractMeasureMap(measures) {
  const map = {};
  for (const m of measures || []) {
    if (m.value !== undefined) {
      map[m.metric] = m.value;
    } else if (Array.isArray(m.periods) && m.periods.length > 0) {
      map[m.metric] = m.periods[0].value;
    }
  }
  return map;
}

async function fetchSonarData({ baseUrl, projectKey, prNumber, expectedSha, sonarToken }) {
  if (!sonarToken) {
    return { configured: false };
  }

  try {
    await waitForPrAnalysis(baseUrl, projectKey, prNumber, expectedSha, sonarToken);

    const prParam = prNumber ? `&pullRequest=${encodeURIComponent(prNumber)}` : '';
    const prMetrics = [
      'new_bugs',
      'new_vulnerabilities',
      'new_code_smells',
      'new_security_hotspots',
      'new_coverage',
      'new_duplicated_lines_density',
    ].join(',');
    const mainMetrics = [
      'bugs',
      'vulnerabilities',
      'code_smells',
      'security_hotspots',
      'coverage',
      'duplicated_lines_density',
      'reliability_rating',
      'security_rating',
      'sqale_rating',
    ].join(',');

    const [qgData, prMeasuresData, mainMeasuresData, issuesData, hotspotsData] = await Promise.all([
      sonarGet(baseUrl, `/api/qualitygates/project_status?projectKey=${encodeURIComponent(projectKey)}${prParam}`, sonarToken),
      sonarGet(baseUrl, `/api/measures/component?component=${encodeURIComponent(projectKey)}${prParam}&metricKeys=${prMetrics}`, sonarToken),
      sonarGet(baseUrl, `/api/measures/component?component=${encodeURIComponent(projectKey)}&metricKeys=${mainMetrics}`, sonarToken),
      sonarGet(baseUrl, `/api/issues/search?componentKeys=${encodeURIComponent(projectKey)}${prParam}&resolved=false&ps=100&s=SEVERITY&asc=false`, sonarToken),
      sonarGet(baseUrl, `/api/hotspots/search?projectKey=${encodeURIComponent(projectKey)}${prParam}&status=TO_REVIEW&ps=50`, sonarToken),
    ]);

    return {
      configured: true,
      qualityGate: qgData?.projectStatus || null,
      prMeasures: extractMeasureMap(prMeasuresData?.component?.measures),
      mainMeasures: extractMeasureMap(mainMeasuresData?.component?.measures),
      issues: Array.isArray(issuesData?.issues) ? issuesData.issues : [],
      hotspots: Array.isArray(hotspotsData?.hotspots) ? hotspotsData.hotspots : [],
    };
  } catch (err) {
    console.error(`Erro ao consultar SonarQube Cloud: ${err.message}`);
    return { configured: true, error: err.message };
  }
}

function formatStepStatus(outcome) {
  switch (outcome) {
    case 'success':
      return '✅ Sucesso';
    case 'failure':
      return '❌ Falhou';
    case 'skipped':
      return '⏭️ Pulado';
    case 'cancelled':
      return '⚪ Cancelado';
    default:
      return '⚠️ Indefinido';
  }
}

function formatRating(rating) {
  const num = Number(rating);
  if (num === 1) return '🟢 A';
  if (num === 2) return '🟡 B';
  if (num === 3) return '🟠 C';
  if (num === 4) return '🔴 D';
  if (num === 5) return '⛔ E';
  return '—';
}

function formatPercent(value) {
  if (value === undefined || value === null || value === '') return '—';
  const num = Number(value);
  return Number.isNaN(num) ? String(value) : `${num.toFixed(1)}%`;
}

function formatSeverityBadge(severity) {
  switch (severity) {
    case 'BLOCKER':
      return '⛔ Blocker';
    case 'CRITICAL':
      return '🔴 Critical';
    case 'MAJOR':
      return '🟠 Major';
    case 'MINOR':
      return '🟡 Minor';
    case 'INFO':
      return 'ℹ️ Info';
    default:
      return severity || 'N/A';
  }
}

function formatTypeBadge(type) {
  switch (type) {
    case 'BUG':
      return '🐛 Bug';
    case 'VULNERABILITY':
      return '🛡️ Vulnerabilidade';
    case 'CODE_SMELL':
      return '🧹 Code Smell';
    case 'SECURITY_HOTSPOT':
      return '🔒 Hotspot';
    default:
      return type || 'Issue';
  }
}

function cleanComponentPath(component, projectKey) {
  return String(component || '').replace(`${projectKey}:`, '').replaceAll('\\', '/');
}

function escapeTableCell(text) {
  return String(text || '').replaceAll('|', '\\|').replace(/\r?\n/g, ' ').trim();
}

function countSeverities(issues) {
  const counts = { BLOCKER: 0, CRITICAL: 0, MAJOR: 0, MINOR: 0, INFO: 0 };
  for (const issue of issues || []) {
    if (counts[issue.severity] !== undefined) {
      counts[issue.severity] += 1;
    }
  }
  return counts;
}

function renderReport({
  commitSha,
  fullSha,
  repoUrl,
  runUrl,
  prNumber,
  projectKey,
  sonarHost,
  buildJobStatus,
  sonarJobStatus,
  stepSummary,
  testReport,
  backendTests,
  backendCoverage,
  sonar,
}) {
  const qgStatus = sonar?.qualityGate?.status || null;
  const qgFailed = qgStatus === 'ERROR';
  const pipelineFailed = buildJobStatus !== 'success' || sonarJobStatus === 'failure' || qgFailed;

  const sonarPrUrl = prNumber
    ? `${sonarHost.replace(/\/+$/, '')}/dashboard?id=${encodeURIComponent(projectKey)}&pullRequest=${encodeURIComponent(prNumber)}`
    : `${sonarHost.replace(/\/+$/, '')}/dashboard?id=${encodeURIComponent(projectKey)}`;

  const lintOutcome = stepSummary?.lint || (buildJobStatus === 'success' ? 'success' : 'unknown');
  const testOutcome = stepSummary?.test || (buildJobStatus === 'success' ? 'success' : 'unknown');
  const buildOutcome = stepSummary?.build || (buildJobStatus === 'success' ? 'success' : 'unknown');
  const backendOutcome = stepSummary?.backend || null;

  let testStatusCell = formatStepStatus(testOutcome);
  let testDetailsCell = '`node --test`';
  if (testReport.found) {
    const durationText = testReport.durationMs !== null ? ` · ${Math.round(testReport.durationMs)}ms` : '';
    if (testReport.failed > 0) {
      testStatusCell = `❌ ${testReport.failed} falharam`;
    } else {
      testStatusCell = `✅ ${testReport.passed} passaram`;
    }
    testDetailsCell = `${testReport.total} total (${testReport.failed} falhas, ${testReport.skipped} ignorados)${durationText}`;
  }

  let backendTestStatusCell = formatStepStatus(backendOutcome);
  let backendTestDetailsCell = 'Java 21 / Spring Boot / Flyway (PostgreSQL 16)';
  if (backendTests?.found) {
    backendTestStatusCell = backendTests.failed > 0
      ? `❌ ${backendTests.failed} falharam`
      : `✅ ${backendTests.passed} passaram`;
    backendTestDetailsCell = `${backendTests.total} total (${backendTests.failed} falhas, ${backendTests.skipped} ignorados) · PostgreSQL 16`;
  }

  let qgStatusCell = '⏭️ Não configurado';
  let qgDetailsCell = 'Adicione o secret `SONAR_TOKEN` para ativar';
  if (sonar?.configured) {
    if (buildJobStatus !== 'success' && sonarJobStatus === 'skipped') {
      qgStatusCell = '⏭️ Pulado';
      qgDetailsCell = 'Aguardando `build` passar';
    } else if (qgStatus === 'OK') {
      qgStatusCell = '✅ Aprovado (OK)';
      qgDetailsCell = `[Acessar Dashboard do PR](${sonarPrUrl})`;
    } else if (qgStatus === 'ERROR') {
      qgStatusCell = '❌ Reprovado';
      qgDetailsCell = `[Ver pendências no SonarQube Cloud](${sonarPrUrl})`;
    } else if (sonarJobStatus === 'failure') {
      qgStatusCell = '❌ Erro no scan';
      qgDetailsCell = `[Ver log no Actions](${runUrl})`;
    } else {
      qgStatusCell = '⚠️ Indisponível';
      qgDetailsCell = `[Acessar Dashboard do PR](${sonarPrUrl})`;
    }
  }

  const lines = [];
  lines.push('## 🤖 lista-precos CI — Relatório de Validação do PR');
  lines.push('');
  lines.push(pipelineFailed ? '### 🔴 Falhas Detectadas na Pipeline' : '### 🟢 Pipeline Aprovada com Sucesso');
  lines.push('');
  lines.push(
    `> Commit analisado: \`${commitSha}\` | [Ver Execução no GitHub Actions](${runUrl}) | [Painel SonarQube Cloud](${sonarPrUrl})`
  );
  lines.push('');
  lines.push('### 📋 Visão Consolidada');
  lines.push('');
  lines.push('| Componente | Etapa | Status | Detalhes / Métricas |');
  lines.push('| :--- | :--- | :---: | :--- |');
  if (backendOutcome || backendTests?.found) {
    lines.push(`| **Backend** (Spring Boot) | Build & Flyway | ${formatStepStatus(backendOutcome)} | Java 21 / Maven / PostgreSQL 16 |`);
    lines.push(`| | Testes Automatizados | ${backendTestStatusCell} | ${backendTestDetailsCell} |`);
    if (backendCoverage) {
      lines.push(`| | Cobertura (JaCoCo) | 📈 ${backendCoverage.linePct}% | Linhas: ${backendCoverage.linesCovered}/${backendCoverage.totalLines} (${backendCoverage.branchPct}% branches) |`);
    }
  }
  lines.push(`| **Frontend** (React + Vite) | Linter (ESLint) | ${formatStepStatus(lintOutcome)} | \`--max-warnings 0\` |`);
  lines.push(`| | Testes Automatizados | ${testStatusCell} | ${testDetailsCell} |`);
  lines.push(`| | Build de Produção | ${formatStepStatus(buildOutcome)} | Vite Build (\`lista-precos/\`) |`);
  lines.push(`| **Qualidade** (SonarCloud) | Quality Gate | ${qgStatusCell} | ${qgDetailsCell} |`);
  lines.push('');

  const allFailedTests = [
    ...(backendTests?.failedTests || []),
    ...(testReport.failedTests || []),
  ];
  if (allFailedTests.length > 0) {
    lines.push('### ❌ Testes que Falharam');
    lines.push('');
    for (const failed of allFailedTests) {
      lines.push('<details open>');
      lines.push(`<summary><strong>${escapeTableCell(failed.name)}</strong> — ${escapeTableCell(failed.message)}</summary>`);
      lines.push('');
      if (failed.details) {
        lines.push('```text');
        lines.push(failed.details);
        lines.push('```');
      }
      lines.push('</details>');
      lines.push('');
    }
  }

  if (sonar?.configured && sonar.qualityGate) {
    const pr = sonar.prMeasures || {};
    const main = sonar.mainMeasures || {};
    const counts = countSeverities(sonar.issues);

    lines.push('### 🔍 Análise SonarQube Cloud');
    lines.push('');
    lines.push('| Métrica | Neste PR (Código Novo) | Projeto (`main`) | Nota (`main`) |');
    lines.push('| :--- | :---: | :---: | :---: |');
    lines.push(`| 🐛 Bugs | ${pr.new_bugs ?? '0'} | ${main.bugs ?? '—'} | ${formatRating(main.reliability_rating)} |`);
    lines.push(`| 🛡️ Vulnerabilidades | ${pr.new_vulnerabilities ?? '0'} | ${main.vulnerabilities ?? '—'} | ${formatRating(main.security_rating)} |`);
    lines.push(`| 🧹 Code Smells | ${pr.new_code_smells ?? '0'} | ${main.code_smells ?? '—'} | ${formatRating(main.sqale_rating)} |`);
    lines.push(`| 🔒 Security Hotspots | ${pr.new_security_hotspots ?? '0'} | ${main.security_hotspots ?? '—'} | — |`);
    lines.push(`| 📋 Duplicação | ${formatPercent(pr.new_duplicated_lines_density)} | ${formatPercent(main.duplicated_lines_density)} | — |`);
    lines.push(`| 🧪 Cobertura | ${formatPercent(pr.new_coverage)} | ${formatPercent(main.coverage)} | — |`);
    lines.push('');
    lines.push(
      `**Severidades no PR:** ⛔ Blocker \`${counts.BLOCKER}\` · 🔴 Critical \`${counts.CRITICAL}\` · 🟠 Major \`${counts.MAJOR}\` · 🟡 Minor \`${counts.MINOR}\` · ℹ️ Info \`${counts.INFO}\``
    );
    lines.push('');

    if (sonar.issues.length > 0) {
      lines.push(`#### 🛠️ Guia Rápido de Correção (${sonar.issues.length} apontamento${sonar.issues.length > 1 ? 's' : ''})`);
      lines.push('');
      lines.push('> Clique no arquivo para abrir diretamente na linha no GitHub.');
      lines.push('');
      lines.push('| Severidade | Tipo | Arquivo & Linha | Regra | Descrição do Problema |');
      lines.push('| :---: | :---: | :--- | :---: | :--- |');

      for (const issue of sonar.issues) {
        const fullPath = cleanComponentPath(issue.component, projectKey);
        const fileName = path.basename(fullPath);
        const lineNum = issue.line || issue.textRange?.startLine || 1;
        const fileLink = repoUrl && fullSha
          ? `[\`${fileName}:${lineNum}\`](${repoUrl}/blob/${fullSha}/${fullPath}#L${lineNum})`
          : `\`${fileName}:${lineNum}\``;

        lines.push(
          `| ${formatSeverityBadge(issue.severity)} | ${formatTypeBadge(issue.type)} | ${fileLink} | \`${issue.rule}\` | ${escapeTableCell(issue.message)} |`
        );
      }
      lines.push('');
    } else if (sonar.hotspots.length === 0) {
      lines.push('> ✨ Nenhum Bug, Vulnerabilidade, Hotspot ou Code Smell encontrado nas alterações deste PR.');
      lines.push('');
    }

    if (sonar.hotspots.length > 0) {
      lines.push(`#### 🔒 Security Hotspots para Revisar (${sonar.hotspots.length})`);
      lines.push('');
      lines.push('| Probabilidade | Arquivo & Linha | Descrição |');
      lines.push('| :---: | :--- | :--- |');
      for (const hotspot of sonar.hotspots) {
        const fullPath = cleanComponentPath(hotspot.component, projectKey);
        const fileName = path.basename(fullPath);
        const lineNum = hotspot.line || hotspot.textRange?.startLine || 1;
        const fileLink = repoUrl && fullSha
          ? `[\`${fileName}:${lineNum}\`](${repoUrl}/blob/${fullSha}/${fullPath}#L${lineNum})`
          : `\`${fileName}:${lineNum}\``;
        lines.push(
          `| ${escapeTableCell(hotspot.vulnerabilityProbability)} | ${fileLink} | ${escapeTableCell(hotspot.message)} |`
        );
      }
      lines.push('');
    }
  }

  const timestamp = new Date().toLocaleString('pt-BR', { timeZone: 'America/Sao_Paulo' });
  lines.push('---');
  lines.push(`*Relatório gerado automaticamente pelo GitHub Actions em ${timestamp}*`);
  lines.push(REPORT_MARKER);
  lines.push('');

  return lines.join('\n');
}

async function generateReport({ github, context, core }) {
  const baseDir = process.env.GITHUB_WORKSPACE || process.cwd();
  const artifactsDir = path.join(baseDir, 'ci-artifacts');
  const stepSummary = readJsonIfExists(path.join(artifactsDir, 'ci-summary.json'));
  const testReport = parseJunitXml(path.join(artifactsDir, 'test-results.xml'));
  const backendTests = parseSurefireDir(path.join(artifactsDir, 'backend-surefire'));
  const backendCoverage = parseJacocoCsv(path.join(artifactsDir, 'backend-jacoco', 'jacoco.csv'));

  const prNumber = context.issue?.number || context.payload?.pull_request?.number || null;
  const fullSha = context.payload?.pull_request?.head?.sha || context.sha || '';
  const commitSha = fullSha ? fullSha.slice(0, 7) : 'N/A';
  const repoUrl = `${context.serverUrl}/${context.repo.owner}/${context.repo.repo}`;
  const runUrl = `${repoUrl}/actions/runs/${context.runId}`;

  const sonarHost = process.env.SONAR_HOST_URL || DEFAULT_SONAR_HOST;
  const projectKey = process.env.SONAR_PROJECT_KEY || DEFAULT_PROJECT_KEY;
  const sonarToken = process.env.SONAR_TOKEN || '';
  const buildJobStatus = process.env.BUILD_JOB_STATUS || 'unknown';
  const sonarJobStatus = process.env.SONAR_JOB_STATUS || 'unknown';

  const sonar = await fetchSonarData({
    baseUrl: sonarHost,
    projectKey,
    prNumber,
    expectedSha: fullSha,
    sonarToken,
  });

  const markdown = renderReport({
    commitSha,
    fullSha,
    repoUrl,
    runUrl,
    prNumber,
    projectKey,
    sonarHost,
    buildJobStatus,
    sonarJobStatus,
    stepSummary,
    testReport,
    backendTests,
    backendCoverage,
    sonar,
  });

  if (process.env.GITHUB_STEP_SUMMARY) {
    fs.appendFileSync(process.env.GITHUB_STEP_SUMMARY, `${markdown}\n`);
  }

  if (!prNumber || !github?.rest?.issues) {
    console.log(markdown);
    return markdown;
  }

  try {
    const { data: comments } = await github.rest.issues.listComments({
      ...context.repo,
      issue_number: prNumber,
      per_page: 100,
    });

    const existing = comments.find((c) => c.body && c.body.includes(REPORT_MARKER));
    if (existing) {
      await github.rest.issues.updateComment({
        ...context.repo,
        comment_id: existing.id,
        body: markdown,
      });
      console.log(`Comentário #${existing.id} atualizado no PR #${prNumber}.`);
    } else {
      await github.rest.issues.createComment({
        ...context.repo,
        issue_number: prNumber,
        body: markdown,
      });
      console.log(`Comentário de relatório criado no PR #${prNumber}.`);
    }
  } catch (err) {
    console.error(`Falha ao publicar relatório no PR #${prNumber}: ${err.message}`);
    if (core?.warning) {
      core.warning(`Falha ao publicar relatório no PR: ${err.message}`);
    }
  }

  return markdown;
}

generateReport.parseJunitXml = parseJunitXml;
generateReport.renderReport = renderReport;
generateReport.formatSeverityBadge = formatSeverityBadge;
generateReport.formatTypeBadge = formatTypeBadge;

module.exports = generateReport;
