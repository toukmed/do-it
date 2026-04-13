export type SourceType = 'URL' | 'SEARCH_QUERY';

export interface LearningSource {
  id: number;
  sourceType: SourceType;
  value: string;
  createdAt: string;
}

export interface LearningSourceRequest {
  sourceType: SourceType;
  value: string;
}

export interface LearningTopic {
  id: number;
  name: string;
  description: string | null;
  dailyStudyGoalMinutes: number;
  active: boolean;
  sources: LearningSource[];
  createdAt: string;
  updatedAt: string;
}

export interface LearningTopicRequest {
  name: string;
  description: string | null;
  dailyStudyGoalMinutes: number;
  active: boolean;
}

export interface LearningDigest {
  id: number;
  topicId: number;
  topicName: string;
  digestDate: string; // ISO date
  content: string;
  reflection: string | null;
  generatedAt: string;
  createdAt: string;
  updatedAt: string;
}

