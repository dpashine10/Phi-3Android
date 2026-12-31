# Phi-3 Android – Offline AI Chat App

An Android chatbot powered by a fine-tuned **Microsoft Phi-3 Mini 4K Instruct** model. The app runs the language model directly on the device using ONNX Runtime GenAI, allowing users to chat with an AI without requiring an internet connection or cloud-based inference.

## Features

- **Offline AI Chat:** Run AI inference locally on an Android device.
- **Fine-tuned Model:** Phi-3 Mini 4K Instruct fine-tuned on a basic question-and-answer dataset.
- **4-bit Quantization:** Reduced model size for mobile deployment.
- **Conversation Memory:** Custom memory management to retain conversational context across messages.
- **Streaming Responses:** Generate responses incrementally.
- **Android Integration:** Java-based Android application with a chat interface.
- **Configurable Generation:** Includes settings such as maximum response length and length penalty.

## Model Training

The base model, `microsoft/Phi-3-mini-4k-instruct`, was fine-tuned using LoRA (Low-Rank Adaptation) in Google Colab.

- **Dataset:** `clean_factual_chat.jsonl`
- **Training Framework:** PyTorch, Hugging Face Transformers, PEFT
- **Fine-tuning Method:** LoRA
- **Training Epochs:** 1
- **Maximum Training Samples:** 20,000
- **Model Output:** Merged FP16 model, subsequently converted for mobile inference

The trained model was further quantized to 4-bit for deployment on Android.

## Tech Stack

- **Language:** Java
- **Platform:** Android
- **Base Model:** Microsoft Phi-3 Mini 4K Instruct
- **Fine-tuning:** LoRA
- **Inference:** ONNX Runtime GenAI
- **Training:** PyTorch, Hugging Face Transformers, PEFT
- **Model Optimization:** 4-bit Quantization

## How It Works

1. Fine-tune Phi-3 Mini using LoRA on a question-and-answer dataset.
2. Merge the trained LoRA adapter with the original model.
3. Convert and quantize the model for mobile inference.
4. Bundle the model files within the Android application.
5. Load the model using ONNX Runtime GenAI.
6. Generate responses locally while maintaining conversation history through custom memory management.

## Project Structure

```text
Phi-3Android/
├── app/
│   └── src/
│       └── main/
│           ├── assets/
│           │   └── onnx/
│           ├── java/
│           │   └── com/example/aichat/
│           │       └── ChatAdapter.java
│           └── ...
├── ...
```

## Limitations

- Inference speed depends on the Android device's hardware.
- The model has limited context capacity.
- Quantization and mobile resource constraints can affect response quality.
- The model may generate inaccurate or incomplete answers.

## Goal

Explore the deployment of fine-tuned Large Language Models on mobile devices, focusing on offline inference, model optimization, and conversational context management.

