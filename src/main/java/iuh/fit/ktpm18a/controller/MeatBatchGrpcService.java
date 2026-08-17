package iuh.fit.ktpm18a.controller;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import iuh.fit.ktpm18a.grpc.*;
import iuh.fit.ktpm18a.util.MeatBatchMapper;
import iuh.fit.ktpm18a.service.FabricBatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class MeatBatchGrpcService extends MeatBatchServiceGrpc.MeatBatchServiceImplBase {

    private final FabricBatchService fabricBatchService;
    private final MeatBatchMapper mapper;

    private void handleException(Throwable e, StreamObserver<?> responseObserver) {
        log.error("gRPC error occurred: {}", e.getMessage(), e);
        responseObserver.onError(Status.INTERNAL
                .withDescription("Internal Fabric / Business error: " + e.getMessage())
                .withCause(e)
                .asRuntimeException());
    }

    @Override
    public void batchExists(BatchIdRequest request, StreamObserver<BatchExistsResponse> responseObserver) {
        try {
            boolean exists = fabricBatchService.batchExists(request.getBatchId());
            responseObserver.onNext(BatchExistsResponse.newBuilder().setExists(exists).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void getBatch(BatchIdRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.getBatch(request.getBatchId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void getBatchHistory(BatchIdRequest request, StreamObserver<BatchHistoryResponse> responseObserver) {
        try {
            String historyJson = fabricBatchService.getBatchHistory(request.getBatchId());
            responseObserver.onNext(BatchHistoryResponse.newBuilder().setHistoryJson(historyJson).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void createBatch(CreateBatchRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.createBatch(
                    request.getBatchId(),
                    request.getFarmId(),
                    request.getAnimalType(),
                    request.getQuantity(),
                    request.getCurrentOwner(),
                    request.getCreatedAt()
            );
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void updateHealthRecord(UpdateHealthRecordRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.updateHealthRecord(request.getBatchId(), request.getHealthRecord());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void requestTransport(BatchIdRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.requestTransport(request.getBatchId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void verifyHealth(VerifyHealthRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.verifyHealth(request.getBatchId(), request.getResult());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void inspectMeat(InspectMeatRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.inspectMeat(request.getBatchId(), request.getResult());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void acceptTransport(AcceptTransportRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.acceptTransport(request.getBatchId(), request.getTransportInfo());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void deliverToSlaughter(BatchIdRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.deliverToSlaughter(request.getBatchId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void transportToRetail(TransportToRetailRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.transportToRetail(request.getBatchId(), request.getTransportInfo());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void deliverToRetail(BatchIdRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.deliverToRetail(request.getBatchId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void receiveAtSlaughter(ReceiveAtSlaughterRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.receiveAtSlaughter(request.getBatchId(), request.getSlaughterId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void recordSlaughter(RecordSlaughterRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.recordSlaughter(request.getBatchId(), request.getSlaughterInfo());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void packageMeat(PackageMeatRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.packageMeat(request.getBatchId(), request.getPackageInfo());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void transferToWholesale(BatchIdRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.transferToWholesale(request.getBatchId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void receiveWholesale(ReceiveWholesaleRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.receiveWholesale(request.getBatchId(), request.getWholesaleId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void receiveRetail(ReceiveRetailRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.receiveRetail(request.getBatchId(), request.getRetailId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void putOnShelf(BatchIdRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.putOnShelf(request.getBatchId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void sellProduct(BatchIdRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.sellProduct(request.getBatchId());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void suspendBatch(SuspendBatchRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.suspendBatch(request.getBatchId(), request.getReason());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void recallBatch(RecallBatchRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.recallBatch(request.getBatchId(), request.getReason());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }

    @Override
    public void releaseBatch(ReleaseBatchRequest request, StreamObserver<MeatBatchResponse> responseObserver) {
        try {
            String json = fabricBatchService.releaseBatch(request.getBatchId(), request.getTargetStatus());
            responseObserver.onNext(mapper.toProtoResponse(json));
            responseObserver.onCompleted();
        } catch (Exception e) {
            handleException(e, responseObserver);
        }
    }
}
