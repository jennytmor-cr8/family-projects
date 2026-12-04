# family-projects

Small things I build for my family. Each project lives in its own folder and runs on its own.

| Folder | What it is |
| --- | --- |
| [`mad-hakaas/`](./mad-hakaas) | ⚡ מד הכעס — a Hebrew web game for practising proportional reactions: telling apart how big an event is, how strong the feeling is, and which response fits. React + TypeScript + Vite, no backend, progress in localStorage. |
| [`minecraft-math-mod/`](./minecraft-math-mod) | 🧮 Math Practice — a Fabric mod for Minecraft Java 1.21.1: pick math topics, get a Hebrew question every few minutes, answer correctly and choose one of three prizes. Built with Gradle (see its README). |

## Running a project

`mad-hakaas` is a standalone npm project (`minecraft-math-mod` is a Gradle project, see its README):

```bash
cd mad-hakaas
npm install
npm run dev
```

See the project's own README for build and test instructions.
