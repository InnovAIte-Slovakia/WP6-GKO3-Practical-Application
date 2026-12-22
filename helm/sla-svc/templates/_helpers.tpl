# Generated/modified by AI opencode, used model google/gemini-4-neon
{{/*
return the proper image with registry prefix
*/}}
{{- define "sla-svc.image" -}}
{{- $registryname := .Values.image.registry -}}
{{- $repositoryname := .Values.image.repository -}}
{{- $tag := .Values.image.tag | toString | default .Chart.AppVersion -}}
{{- printf "%s/%s:%s" $registryname $repositoryname $tag -}}
{{- end -}}

{{/*
Expand the name of the chart.
*/}}
{{- define "sla-svc.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Create a default fully qualified app name.
*/}}
{{- define "sla-svc.fullname" -}}
{{- if .Values.fullnameOverride }}
{{- .Values.fullnameOverride | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- $name := default .Chart.Name .Values.nameOverride }}
{{- if contains $name .Release.Name }}
{{- .Release.Name | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- printf "%s-%s" .Release.Name $name | trunc 63 | trimSuffix "-" }}
{{- end }}
{{- end }}
{{- end }}

{{/*
Create chart name and version as used by the chart label.
*/}}
{{- define "sla-svc.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Common labels
*/}}
{{- define "sla-svc.labels" -}}
helm.sh/chart: {{ include "sla-svc.chart" . }}
{{ include "sla-svc.selectorLabels" . }}
{{- if .Chart.AppVersion }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
{{- end }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{/*
Selector labels
*/}}
{{- define "sla-svc.selectorLabels" -}}
app.kubernetes.io/name: {{ include "sla-svc.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}

{{/*
Create the name of the service account to use.
*/}}
{{- define "sla-svc.serviceAccountName" -}}
{{- if .Values.serviceAccount.create }}
{{- default (include "sla-svc.fullname" .) .Values.serviceAccount.name }}
{{- else }}
{{- default "default" .Values.serviceAccount.name }}
{{- end }}
{{- end }}

{{/*
Name of the application Secret (SLAV3_CLIENT_SECRET, plus standalone vars when not sharing gko3-svc-secrets).
*/}}
{{- define "sla-svc.secretName" -}}
{{- include "sla-svc.fullname" . }}-secrets
{{- end }}
