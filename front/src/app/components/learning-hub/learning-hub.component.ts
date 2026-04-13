import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LearningService } from '../../services/learning.service';
import { LearningTopic, LearningTopicRequest, LearningSourceRequest, LearningDigest, SourceType } from '../../models/learning.model';

@Component({
  selector: 'app-learning-hub',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './learning-hub.component.html',
  styleUrl: './learning-hub.component.scss'
})
export class LearningHubComponent implements OnInit {
  activeTab = signal<'topics' | 'digests'>('topics');
  topics = signal<LearningTopic[]>([]);
  todayDigests = signal<LearningDigest[]>([]);
  loading = signal(false);
  digestLoading = signal(false);

  // Topic form
  showTopicForm = signal(false);
  editingTopic = signal<LearningTopic | null>(null);
  topicForm = signal<LearningTopicRequest>({ name: '', description: null, dailyStudyGoalMinutes: 15, active: true });

  // Source form
  showSourceForm = signal<number | null>(null); // topicId or null
  sourceType = signal<SourceType>('URL');
  sourceValue = signal('');

  // Expanded topic
  expandedTopicId = signal<number | null>(null);

  // Digest detail
  selectedDigest = signal<LearningDigest | null>(null);
  reflectionText = signal('');
  savingReflection = signal(false);
  generatingDigest = signal<number | null>(null); // topicId being generated
  generatingAll = signal(false);
  generationMessage = signal<string | null>(null);

  constructor(private learningService: LearningService) {}

  ngOnInit(): void {
    this.loadTopics();
    this.loadTodayDigests();
  }

  switchTab(tab: 'topics' | 'digests'): void {
    this.activeTab.set(tab);
    if (tab === 'digests') {
      this.loadTodayDigests();
    }
  }

  // ── Topics ──────────────────────────────────────────────────────────────────

  loadTopics(): void {
    this.loading.set(true);
    this.learningService.getAllTopics().subscribe({
      next: topics => {
        this.topics.set(topics);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  openNewTopicForm(): void {
    this.editingTopic.set(null);
    this.topicForm.set({ name: '', description: null, dailyStudyGoalMinutes: 15, active: true });
    this.showTopicForm.set(true);
  }

  openEditTopicForm(topic: LearningTopic): void {
    this.editingTopic.set(topic);
    this.topicForm.set({
      name: topic.name,
      description: topic.description,
      dailyStudyGoalMinutes: topic.dailyStudyGoalMinutes,
      active: topic.active
    });
    this.showTopicForm.set(true);
  }

  cancelTopicForm(): void {
    this.showTopicForm.set(false);
    this.editingTopic.set(null);
  }

  saveTopic(): void {
    const form = this.topicForm();
    if (!form.name.trim()) return;

    const editing = this.editingTopic();
    if (editing) {
      this.learningService.updateTopic(editing.id, form).subscribe({
        next: () => {
          this.loadTopics();
          this.cancelTopicForm();
        }
      });
    } else {
      this.learningService.createTopic(form).subscribe({
        next: () => {
          this.loadTopics();
          this.cancelTopicForm();
        }
      });
    }
  }

  deleteTopic(id: number): void {
    if (!confirm('Supprimer ce sujet et toutes ses sources / digests ?')) return;
    this.learningService.deleteTopic(id).subscribe({
      next: () => this.loadTopics()
    });
  }

  toggleExpand(topicId: number): void {
    this.expandedTopicId.set(this.expandedTopicId() === topicId ? null : topicId);
  }

  // ── Sources ─────────────────────────────────────────────────────────────────

  openSourceForm(topicId: number): void {
    this.showSourceForm.set(topicId);
    this.sourceType.set('URL');
    this.sourceValue.set('');
  }

  cancelSourceForm(): void {
    this.showSourceForm.set(null);
  }

  addSource(topicId: number): void {
    const value = this.sourceValue().trim();
    if (!value) return;

    const request: LearningSourceRequest = {
      sourceType: this.sourceType(),
      value
    };

    this.learningService.addSource(topicId, request).subscribe({
      next: () => {
        this.loadTopics();
        this.cancelSourceForm();
      }
    });
  }

  deleteSource(topicId: number, sourceId: number): void {
    this.learningService.deleteSource(topicId, sourceId).subscribe({
      next: () => this.loadTopics()
    });
  }

  // ── Digests ─────────────────────────────────────────────────────────────────

  loadTodayDigests(): void {
    this.digestLoading.set(true);
    this.learningService.getTodayDigests().subscribe({
      next: digests => {
        this.todayDigests.set(digests);
        this.digestLoading.set(false);
      },
      error: () => this.digestLoading.set(false)
    });
  }

  generateDigest(topicId: number): void {
    const topic = this.topics().find(t => t.id === topicId);
    this.generatingDigest.set(topicId);
    this.generationMessage.set(`⚡ Génération du digest pour « ${topic?.name ?? 'le sujet'} »…`);
    this.learningService.generateDigest(topicId).subscribe({
      next: () => {
        this.generatingDigest.set(null);
        this.generationMessage.set(`✅ Digest « ${topic?.name ?? ''} » généré avec succès !`);
        this.loadTodayDigests();
        setTimeout(() => this.generationMessage.set(null), 4000);
      },
      error: () => {
        this.generatingDigest.set(null);
        this.generationMessage.set(`❌ Échec de la génération pour « ${topic?.name ?? ''} ».`);
        setTimeout(() => this.generationMessage.set(null), 4000);
      }
    });
  }

  generateAllDigests(): void {
    const eligibleTopics = this.topics().filter(t => t.active && t.sources.length > 0);
    if (eligibleTopics.length === 0) return;

    this.generatingAll.set(true);
    this.generationMessage.set(`⚡ Génération des digests pour ${eligibleTopics.length} sujet(s)…`);

    let completed = 0;
    let errors = 0;

    for (const topic of eligibleTopics) {
      this.learningService.generateDigest(topic.id).subscribe({
        next: () => {
          completed++;
          this.checkAllDone(completed, errors, eligibleTopics.length);
        },
        error: () => {
          completed++;
          errors++;
          this.checkAllDone(completed, errors, eligibleTopics.length);
        }
      });
    }
  }

  private checkAllDone(completed: number, errors: number, total: number): void {
    if (completed < total) return;
    this.generatingAll.set(false);
    this.loadTodayDigests();
    if (errors === 0) {
      this.generationMessage.set(`✅ ${total} digest(s) généré(s) avec succès !`);
    } else {
      this.generationMessage.set(`⚠️ ${total - errors}/${total} digest(s) généré(s) — ${errors} erreur(s).`);
    }
    setTimeout(() => this.generationMessage.set(null), 5000);
  }

  hasEligibleTopics(): boolean {
    return this.topics().some(t => t.active && t.sources.length > 0);
  }

  openDigest(digest: LearningDigest): void {
    this.selectedDigest.set(digest);
    this.reflectionText.set(digest.reflection || '');
  }

  closeDigest(): void {
    this.selectedDigest.set(null);
  }

  saveReflection(): void {
    const digest = this.selectedDigest();
    if (!digest) return;

    this.savingReflection.set(true);
    this.learningService.saveReflection(digest.id, this.reflectionText()).subscribe({
      next: updated => {
        this.selectedDigest.set(updated);
        this.savingReflection.set(false);
        this.loadTodayDigests();
      },
      error: () => this.savingReflection.set(false)
    });
  }

  updateTopicFormField(field: string, value: any): void {
    this.topicForm.update(f => ({ ...f, [field]: value }));
  }

  /**
   * Basic Markdown-to-HTML renderer (no external dependency).
   * Handles: headings, bold, italic, lists, code, blockquotes, hr, links.
   */
  formatMarkdown(md: string): string {
    if (!md) return '';
    let html = md
      // Escape dangerous tags
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      // Headings
      .replace(/^### (.+)$/gm, '<h3>$1</h3>')
      .replace(/^## (.+)$/gm, '<h2>$1</h2>')
      .replace(/^# (.+)$/gm, '<h1>$1</h1>')
      // Horizontal rules
      .replace(/^---$/gm, '<hr/>')
      // Bold & italic
      .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
      .replace(/\*(.+?)\*/g, '<em>$1</em>')
      // Inline code
      .replace(/`(.+?)`/g, '<code>$1</code>')
      // Blockquotes
      .replace(/^&gt; (.+)$/gm, '<blockquote>$1</blockquote>')
      // Unordered list items
      .replace(/^[-*] (.+)$/gm, '<li>$1</li>')
      // Ordered list items
      .replace(/^\d+\. (.+)$/gm, '<li>$1</li>')
      // Links
      .replace(/\[(.+?)\]\((.+?)\)/g, '<a href="$2" target="_blank" rel="noopener">$1</a>')
      // Paragraphs (double newline)
      .replace(/\n\n/g, '</p><p>')
      // Single newlines within paragraphs
      .replace(/\n/g, '<br/>');
    return '<p>' + html + '</p>';
  }
}


