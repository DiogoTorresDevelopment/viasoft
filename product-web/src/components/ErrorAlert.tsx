import type { ProblemDetail } from '../types/api'

export default function ErrorAlert({ problem }: { problem: ProblemDetail }) {
  if (!problem) return null
  return (
    <div className="border border-red-300 bg-red-50 text-red-800 p-3 rounded">
      <div className="font-semibold">{problem.title ?? 'Erro'}</div>
      <div className="text-sm">{problem.detail}</div>
      {problem.fields && (
        <ul className="mt-2 list-disc pl-6 text-sm">
          {Object.entries(problem.fields).map(([k, v]) => (<li key={k}><b>{k}</b>: {v}</li>))}
        </ul>
      )}
      {problem.correlationId && (
        <div className="text-xs mt-2 text-gray-600">correlationId: {problem.correlationId}</div>
      )}
    </div>
  )
}
